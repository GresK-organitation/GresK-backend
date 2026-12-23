package com.gresk.modules.agenda.domain.model;

import com.gresk.modules.agenda.domain.exception.CalendarAccountAlreadyConnectedException;
import com.gresk.modules.agenda.domain.exception.CalendarSyncInProgressException;
import com.gresk.modules.agenda.domain.exception.CalendarSyncNotConnectedException;
import com.gresk.modules.agenda.domain.model.valueobject.CalendarProvider;
import com.gresk.modules.agenda.domain.model.valueobject.OAuthTokenRef;
import com.gresk.modules.agenda.domain.model.valueobject.SyncFailure;
import com.gresk.modules.agenda.domain.model.valueobject.SyncStatus;
import com.gresk.modules.agenda.domain.model.valueobject.WatchChannel;
import com.gresk.shared.domain.id.PromoterId;
import lombok.Builder;
import lombok.Getter;

import java.time.Duration;
import java.time.Instant;

/**
 * Un calendario de Google o de Outlook conectado a la agenda de una promotora.
 *
 * <p>Solo se sincroniza una vez a la vez: {@link #startSync} la reserva y {@link #finishSync} o {@link #failSync} la sueltan. Si el proceso
 * muere a medias, la reserva caduca sola.
 */
@Getter
public final class CalendarSyncAccount {

    private static final Duration LEASE = Duration.ofMinutes(15);

    private final CalendarSyncAccountId id;
    private final PromoterId promoterId;
    private final CalendarProvider provider;
    private final Instant createdAt;
    private String externalAccountEmail;
    /** Lo que el proveedor tiene que repetir en cada aviso para que nos lo creamos. */
    private String clientStateSecret;
    private OAuthTokenRef tokens;
    private SyncStatus status;
    private String syncToken;
    private Instant lastSyncedAt;
    private Instant syncingUntil;
    /** Nombre de un {@link SyncFailure}; en las cuentas antiguas, un texto libre que no se enseña. */
    private String lastError;
    private WatchChannel watchChannel;

    @Builder(builderMethodName = "reconstitute", builderClassName = "Reconstitution")
    private CalendarSyncAccount(CalendarSyncAccountId id, PromoterId promoterId, CalendarProvider provider, Instant createdAt,
                                String externalAccountEmail, String clientStateSecret, OAuthTokenRef tokens, SyncStatus status,
                                String syncToken, Instant lastSyncedAt, Instant syncingUntil, String lastError, WatchChannel watchChannel) {
        this.id = id;
        this.promoterId = promoterId;
        this.provider = provider;
        this.createdAt = createdAt;
        this.externalAccountEmail = externalAccountEmail;
        this.clientStateSecret = clientStateSecret;
        this.tokens = tokens;
        this.status = status;
        this.syncToken = syncToken;
        this.lastSyncedAt = lastSyncedAt;
        this.syncingUntil = syncingUntil;
        this.lastError = lastError;
        this.watchChannel = watchChannel;
    }

    public static CalendarSyncAccount connect(PromoterId promoterId, CalendarProvider provider, String email, OAuthTokenRef tokens, String secret) {
        return reconstitute().id(CalendarSyncAccountId.generate()).promoterId(promoterId).provider(provider).createdAt(Instant.now())
                .externalAccountEmail(email).tokens(tokens).clientStateSecret(secret).status(SyncStatus.CONNECTED).build();
    }

    /** Vuelve a conectar. Con otra cuenta del proveedor se empieza de cero; con la misma, se sigue donde se dejó. */
    public void reconnect(String email, OAuthTokenRef newTokens, String secret) {
        requireNotConnected();
        if (!isAccountOf(email)) syncToken = null;
        externalAccountEmail = email;
        tokens = newTokens;
        clientStateSecret = secret;
        status = SyncStatus.CONNECTED;
        lastError = null;
        watchChannel = null;
        syncingUntil = null;
    }

    public void requireNotConnected() {
        if (status == SyncStatus.CONNECTED) throw new CalendarAccountAlreadyConnectedException(provider);
    }

    public boolean isAccountOf(String email) {
        return externalAccountEmail != null && externalAccountEmail.equalsIgnoreCase(email);
    }

    /** Olvida los tokens. La correspondencia con los eventos se conserva por si vuelve a conectarse. */
    public void disconnect() {
        status = SyncStatus.DISCONNECTED;
        tokens = null;
        syncToken = null;
        watchChannel = null;
        lastError = null;
        syncingUntil = null;
    }

    public void startSync(Instant now) {
        if (!canSync()) throw new CalendarSyncNotConnectedException(id);
        if (syncingUntil != null && syncingUntil.isAfter(now)) throw new CalendarSyncInProgressException(id);
        syncingUntil = now.plus(LEASE);
    }

    /** Si la han desconectado a media sincronización, se queda desconectada. */
    public void finishSync(String newSyncToken, Instant now) {
        syncingUntil = null;
        if (!canSync()) return;
        status = SyncStatus.CONNECTED;
        syncToken = newSyncToken;
        lastSyncedAt = now;
        lastError = null;
    }

    public void failSync(SyncFailure failure) {
        syncingUntil = null;
        if (!canSync()) return;
        status = failure == SyncFailure.AUTHORIZATION_LOST ? SyncStatus.TOKEN_EXPIRED : SyncStatus.ERROR;
        lastError = failure.name();
    }

    public void renewTokens(OAuthTokenRef renewed) {
        if (canSync()) tokens = renewed;
    }

    public void watchThrough(WatchChannel channel) {
        watchChannel = channel;
    }

    /** Un fallo pasajero no la saca de juego. */
    public boolean canSync() {
        return status == SyncStatus.CONNECTED || status == SyncStatus.ERROR;
    }

    public boolean needsWatch(Instant limit) {
        return watchChannel == null || watchChannel.expiresAt() == null || watchChannel.expiresAt().isBefore(limit);
    }
}
