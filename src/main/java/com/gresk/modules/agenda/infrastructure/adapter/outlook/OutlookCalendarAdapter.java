package com.gresk.modules.agenda.infrastructure.adapter.outlook;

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

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

/** El calendario principal de una cuenta de Microsoft. El punto de sincronización es el enlace que da Graph para seguir. */
@Slf4j
@Component
@RequiredArgsConstructor
class OutlookCalendarAdapter implements ExternalCalendarPort {

    private static final CalendarProvider OUTLOOK = CalendarProvider.OUTLOOK;
    private static final Duration WINDOW = Duration.ofDays(365);
    private static final int GONE = 410;

    private final OutlookClient client;
    private final OutlookProperties properties;
    private final CalendarTokenCipher cipher;

    @Override
    public CalendarProvider provider() {
        return OUTLOOK;
    }

    @Override
    public boolean isConfigured() {
        return !properties.clientId().isBlank() && !properties.clientSecret().isBlank();
    }

    @Override
    public String authorizationUrl(String state) {
        return UriComponentsBuilder.fromUriString(properties.loginUrl()).pathSegment(properties.tenantId(), "oauth2", "v2.0", "authorize")
                .queryParam("response_type", "code").queryParam("response_mode", "query")
                .queryParam("client_id", "{client}").queryParam("redirect_uri", "{redirect}").queryParam("scope", "{scope}")
                .queryParam("state", "{state}")
                .encode().buildAndExpand(properties.clientId(), properties.redirectUri(), OutlookClient.SCOPES, state).toUriString();
    }

    @Override
    public Connection connect(String authorizationCode) {
        OAuthTokenResponse response = ProviderCalls.call(OUTLOOK, () -> client.exchange(authorizationCode));
        if (response.refreshToken() == null) throw new CalendarProviderFailedException(OUTLOOK, "no ha dado un token de refresco");
        OAuthTokenRef tokens = cipher.encrypt(response, null);
        OutlookDto.Account account = ProviderCalls.call(OUTLOOK, () -> client.account(cipher.bearer(tokens, OUTLOOK)));
        return new Connection(tokens, account.mail() != null ? account.mail() : account.userPrincipalName());
    }

    @Override
    public OAuthTokenRef refresh(OAuthTokenRef tokens) {
        String refreshToken = cipher.refreshToken(tokens, OUTLOOK);
        return cipher.encrypt(ProviderCalls.call(OUTLOOK, () -> client.refresh(refreshToken)), tokens.refreshTokenCiphertext());
    }

    /** Microsoft no deja retirar un solo permiso desde fuera: basta con olvidar los tokens, y la promotora lo puede quitar en su cuenta. */
    @Override
    public void revoke(OAuthTokenRef tokens) {
        log.debug("Microsoft no tiene forma de retirar un permiso; se olvidan los tokens");
    }

    /** Si Graph ya no reconoce el punto de sincronización, se trae todo otra vez. */
    @Override
    public ExternalChanges pull(OAuthTokenRef tokens, String syncToken) {
        String bearer = cipher.bearer(tokens, OUTLOOK);
        return ProviderCalls.call(OUTLOOK, () -> {
            try {
                return readAll(bearer, syncToken);
            } catch (FeignException e) {
                if (e.status() != GONE || syncToken == null) throw e;
                log.info("Graph ha olvidado el punto de sincronización: se empieza de nuevo");
                return readAll(bearer, null);
            }
        });
    }

    private ExternalChanges readAll(String bearer, String syncToken) {
        Instant now = Instant.now();
        List<ExternalEvent> changed = new ArrayList<>();
        List<String> deleted = new ArrayList<>();
        String link = syncToken;
        while (true) {
            OutlookDto.EventPage page = link == null ? client.events(bearer, now, now.plus(WINDOW)) : client.events(bearer, link);
            for (OutlookDto.Event event : page.value() == null ? List.<OutlookDto.Event>of() : page.value()) {
                if (event.removed() != null) deleted.add(event.id());
                else changed.add(toExternal(event));
            }
            if (page.nextLink() == null) return new ExternalChanges(changed, deleted, page.deltaLink() != null ? page.deltaLink() : syncToken);
            link = page.nextLink();
        }
    }

    @Override
    public PushedEvent push(OAuthTokenRef tokens, AgendaEntry entry) {
        EntryDetails details = entry.getDetails();
        Instant end = details.endAt() == null || details.endAt().isBefore(details.startAt()) ? details.startAt() : details.endAt();
        var event = new OutlookDto.NewEvent(details.title(), OutlookDto.Time.at(details.startAt()), OutlookDto.Time.at(end), entry.getId().toString());
        OutlookDto.Event created = ProviderCalls.call(OUTLOOK, () -> client.insert(cipher.bearer(tokens, OUTLOOK), event));
        return new PushedEvent(created.id(), created.etag());
    }

    @Override
    public boolean canWatch() {
        return !properties.webhookUrl().isBlank();
    }

    @Override
    public WatchChannel watch(OAuthTokenRef tokens, String clientStateSecret) {
        OutlookDto.Subscription created = ProviderCalls.call(OUTLOOK, () -> client.subscribe(cipher.bearer(tokens, OUTLOOK), clientStateSecret));
        return new WatchChannel(created.id(), null, created.expirationDateTime());
    }

    @Override
    public void stopWatching(OAuthTokenRef tokens, WatchChannel channel) {
        ProviderCalls.run(OUTLOOK, () -> client.unsubscribe(cipher.bearer(tokens, OUTLOOK), channel.id()));
    }

    /** Un evento de todo el día va de medianoche a medianoche en UTC, con el final en el día siguiente. */
    private static ExternalEvent toExternal(OutlookDto.Event event) {
        Instant start = event.start() == null ? null : event.start().toInstant();
        Instant end = event.end() == null ? null : event.end().toInstant();
        if (event.isAllDay()) {
            start = start == null ? null : midnight(start, 0);
            end = end == null ? null : midnight(end, 1);
        }
        return new ExternalEvent(event.id(), event.subject(), start, end, event.isAllDay(), event.etag());
    }

    private static Instant midnight(Instant utc, int daysBefore) {
        return utc.atZone(ZoneOffset.UTC).toLocalDate().minusDays(daysBefore).atStartOfDay(RecurrenceRule.ZONE).toInstant();
    }
}
