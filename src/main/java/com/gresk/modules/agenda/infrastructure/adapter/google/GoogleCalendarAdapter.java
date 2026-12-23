package com.gresk.modules.agenda.infrastructure.adapter.google;

import com.gresk.modules.agenda.domain.exception.CalendarProviderFailedException;
import com.gresk.modules.agenda.domain.model.AgendaEntry;
import com.gresk.modules.agenda.domain.model.valueobject.CalendarProvider;
import com.gresk.modules.agenda.domain.model.valueobject.EntryDetails;
import com.gresk.modules.agenda.domain.model.valueobject.ExternalChanges;
import com.gresk.modules.agenda.domain.model.valueobject.ExternalEvent;
import com.gresk.modules.agenda.domain.model.valueobject.OAuthTokenRef;
import com.gresk.modules.agenda.domain.model.valueobject.RecurrenceRule;
import com.gresk.modules.agenda.domain.model.valueobject.WatchChannel;
import com.gresk.modules.agenda.domain.port.out.ExternalCalendarPort;
import com.gresk.modules.agenda.domain.port.out.ExternalCalendarPort.Connection;
import com.gresk.modules.agenda.domain.port.out.ExternalCalendarPort.PushedEvent;
import com.gresk.modules.agenda.infrastructure.adapter.CalendarTokenCipher;
import com.gresk.modules.agenda.infrastructure.adapter.OAuthTokenResponse;
import com.gresk.modules.agenda.infrastructure.adapter.ProviderCalls;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

/** El calendario principal de una cuenta de Google. */
@Slf4j
@Component
@RequiredArgsConstructor
class GoogleCalendarAdapter implements ExternalCalendarPort {

    private static final CalendarProvider GOOGLE = CalendarProvider.GOOGLE;
    private static final String SCOPES = "https://www.googleapis.com/auth/calendar.events email";
    private static final int CONFLICT = 409;
    private static final int GONE = 410;

    private final GoogleCalendarClient client;
    private final GoogleCalendarProperties properties;
    private final CalendarTokenCipher cipher;

    @Override
    public CalendarProvider provider() {
        return GOOGLE;
    }

    @Override
    public boolean isConfigured() {
        return !properties.clientId().isBlank() && !properties.clientSecret().isBlank();
    }

    /** {@code prompt=consent} porque, sin preguntar otra vez, Google no vuelve a dar el token de refresco. */
    @Override
    public String authorizationUrl(String state) {
        return UriComponentsBuilder.fromUriString("https://accounts.google.com/o/oauth2/auth")
                .queryParam("response_type", "code").queryParam("access_type", "offline").queryParam("prompt", "consent")
                .queryParam("client_id", "{client}").queryParam("redirect_uri", "{redirect}").queryParam("scope", "{scope}")
                .queryParam("state", "{state}")
                .encode().buildAndExpand(properties.clientId(), properties.redirectUri(), SCOPES, state).toUriString();
    }

    @Override
    public Connection connect(String authorizationCode) {
        OAuthTokenResponse response = ProviderCalls.call(GOOGLE, () -> client.exchange(authorizationCode));
        if (response.refreshToken() == null) throw new CalendarProviderFailedException(GOOGLE, "no ha dado un token de refresco");
        OAuthTokenRef tokens = cipher.encrypt(response, null);
        return new Connection(tokens, ProviderCalls.call(GOOGLE, () -> client.email(cipher.bearer(tokens, GOOGLE))));
    }

    @Override
    public OAuthTokenRef refresh(OAuthTokenRef tokens) {
        String refreshToken = cipher.refreshToken(tokens, GOOGLE);
        return cipher.encrypt(ProviderCalls.call(GOOGLE, () -> client.refresh(refreshToken)), tokens.refreshTokenCiphertext());
    }

    @Override
    public void revoke(OAuthTokenRef tokens) {
        String refreshToken = cipher.refreshToken(tokens, GOOGLE);
        ProviderCalls.run(GOOGLE, () -> client.revoke(refreshToken));
    }

    /** Si Google ya no reconoce el {@code syncToken}, se trae todo otra vez. */
    @Override
    public ExternalChanges pull(OAuthTokenRef tokens, String syncToken) {
        String bearer = cipher.bearer(tokens, GOOGLE);
        return ProviderCalls.call(GOOGLE, () -> {
            try {
                return readAll(bearer, syncToken);
            } catch (FeignException e) {
                if (e.status() != GONE || syncToken == null) throw e;
                log.info("Google ha olvidado el punto de sincronización: se empieza de nuevo");
                return readAll(bearer, null);
            }
        });
    }

    private ExternalChanges readAll(String bearer, String syncToken) {
        Instant now = Instant.now();
        List<ExternalEvent> changed = new ArrayList<>();
        List<String> deleted = new ArrayList<>();
        String pageToken = null;
        String next = syncToken;
        do {
            GoogleCalendarDto.EventPage page = client.events(bearer, syncToken, now, pageToken);
            for (GoogleCalendarDto.Event event : page.items() == null ? List.<GoogleCalendarDto.Event>of() : page.items()) {
                if (event.isCancelled()) deleted.add(event.id());
                else changed.add(toExternal(event));
            }
            pageToken = page.nextPageToken();
            if (page.nextSyncToken() != null) next = page.nextSyncToken();
        } while (pageToken != null);
        return new ExternalChanges(changed, deleted, next);
    }

    /** El id lo ponemos nosotros: si ya existe, es que un intento anterior llegó. */
    @Override
    public PushedEvent push(OAuthTokenRef tokens, AgendaEntry entry) {
        EntryDetails details = entry.getDetails();
        Instant end = details.endAt() == null || details.endAt().isBefore(details.startAt()) ? details.startAt() : details.endAt();
        var event = new GoogleCalendarDto.Event(entry.getId().toString().replace("-", ""), null, details.title(), null,
                GoogleCalendarDto.Time.at(details.startAt()), GoogleCalendarDto.Time.at(end));
        String bearer = cipher.bearer(tokens, GOOGLE);
        return ProviderCalls.call(GOOGLE, () -> {
            try {
                return new PushedEvent(event.id(), client.insert(bearer, event).etag());
            } catch (FeignException e) {
                if (e.status() != CONFLICT) throw e;
                return new PushedEvent(event.id(), null);
            }
        });
    }

    @Override
    public boolean canWatch() {
        return !properties.webhookUrl().isBlank();
    }

    @Override
    public WatchChannel watch(OAuthTokenRef tokens, String clientStateSecret) {
        GoogleCalendarDto.Watch watch = ProviderCalls.call(GOOGLE, () -> client.watch(cipher.bearer(tokens, GOOGLE), clientStateSecret));
        return new WatchChannel(watch.id(), watch.resourceId(), watch.expiration() == null ? null : Instant.ofEpochMilli(watch.expiration()));
    }

    @Override
    public void stopWatching(OAuthTokenRef tokens, WatchChannel channel) {
        ProviderCalls.run(GOOGLE, () -> client.stop(cipher.bearer(tokens, GOOGLE), new GoogleCalendarDto.StopRequest(channel.id(), channel.resourceId())));
    }

    /** En un evento de todo el día, el final que da Google es el día siguiente. */
    private static ExternalEvent toExternal(GoogleCalendarDto.Event event) {
        boolean allDay = event.start() != null && event.start().date() != null;
        Instant start = toInstant(event.start(), 0);
        Instant end = toInstant(event.end(), allDay ? 1 : 0);
        return new ExternalEvent(event.id(), event.summary(), start, end, allDay, event.etag());
    }

    private static Instant toInstant(GoogleCalendarDto.Time time, int daysBefore) {
        if (time == null) return null;
        if (time.dateTime() != null) return OffsetDateTime.parse(time.dateTime()).toInstant();
        return time.date() == null ? null : LocalDate.parse(time.date()).minusDays(daysBefore).atStartOfDay(RecurrenceRule.ZONE).toInstant();
    }
}
