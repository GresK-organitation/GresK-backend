package com.gresk.modules.email.domain.model;

import com.gresk.modules.email.domain.model.valueobject.GmailStatus;
import com.gresk.modules.email.domain.model.valueobject.GmailSyncFailure;
import com.gresk.modules.email.domain.model.valueobject.GmailTokens;
import com.gresk.modules.email.domain.model.valueobject.MailLabel;
import com.gresk.shared.domain.id.PromoterId;
import lombok.Builder;
import lombok.Getter;

import java.time.Duration;
import java.time.Instant;

/**
 * El Gmail conectado de una promotora y hasta dónde se ha leído.
 *
 * <p>{@code lastHistoryId} es la posición en el historial del buzón. Solo avanza cuando se ha guardado todo lo anterior: si algo falla, la
 * siguiente sincronización vuelve a pedirlo. Se sincroniza una vez a la vez; un aviso que llega a media sincronización se apunta y se atiende al
 * acabar. Si el proceso muere, la reserva caduca sola.
 *
 * <p>Solo se leen las conversaciones con la etiqueta que elige la promotora. Sin etiqueta, ninguna.
 */
@Getter
public final class GmailAccount {

    private static final Duration SYNC_LEASE = Duration.ofMinutes(15);

    private final PromoterId promoterId;
    private final String gmailAddress;
    private final Instant connectedAt;
    private GmailTokens tokens;
    private GmailStatus status;
    private Long lastHistoryId;
    /** El aviso más reciente de Gmail. Si va por delante de {@code lastHistoryId}, queda correo por leer. */
    private Long notifiedHistoryId;
    private Instant watchExpiresAt;
    private Instant lastSyncedAt;
    private Instant syncingUntil;
    private GmailSyncFailure lastError;
    /** Null si todavía no ha elegido ninguna. */
    private MailLabel label;

    @Builder(builderMethodName = "reconstitute", builderClassName = "Reconstitution")
    private GmailAccount(PromoterId promoterId, String gmailAddress, Instant connectedAt, GmailTokens tokens, GmailStatus status, Long lastHistoryId,
                         Long notifiedHistoryId, Instant watchExpiresAt, Instant lastSyncedAt, Instant syncingUntil, GmailSyncFailure lastError,
                         MailLabel label) {
        this.promoterId = promoterId;
        this.gmailAddress = gmailAddress;
        this.connectedAt = connectedAt;
        this.tokens = tokens;
        this.status = status;
        this.lastHistoryId = lastHistoryId;
        this.notifiedHistoryId = notifiedHistoryId;
        this.watchExpiresAt = watchExpiresAt;
        this.lastSyncedAt = lastSyncedAt;
        this.syncingUntil = syncingUntil;
        this.lastError = lastError;
        this.label = label;
    }

    /** @param historyId posición actual del buzón: lo anterior a conectar no se lee */
    public static GmailAccount connect(PromoterId promoterId, String gmailAddress, GmailTokens tokens, Long historyId) {
        return reconstitute().promoterId(promoterId).gmailAddress(gmailAddress).connectedAt(Instant.now()).tokens(tokens)
                .status(GmailStatus.CONNECTED).lastHistoryId(historyId).build();
    }

    /** Vuelve a conectar el mismo buzón y sigue donde se quedó, para no perder lo que llegó mientras no había permiso. */
    public void reconnect(GmailTokens newTokens) {
        tokens = newTokens;
        status = GmailStatus.CONNECTED;
        lastError = null;
        syncingUntil = null;
    }

    public void renewTokens(GmailTokens renewed) {
        tokens = renewed;
    }

    /** A partir de ahora solo entran las conversaciones con esta etiqueta. Lo que ya se había leído se queda. */
    public void readOnly(MailLabel chosen) {
        label = chosen;
    }

    public boolean isMailbox(String address) {
        return gmailAddress != null && gmailAddress.equalsIgnoreCase(address);
    }

    public boolean canSync() {
        return status != GmailStatus.EXPIRED;
    }

    /** @return false si es un aviso repetido o antiguo: ya se leyó todo hasta ahí */
    public boolean notify(long historyId) {
        if (notifiedHistoryId == null || historyId > notifiedHistoryId) notifiedHistoryId = historyId;
        return hasUnreadHistory();
    }

    public boolean hasUnreadHistory() {
        return notifiedHistoryId != null && (lastHistoryId == null || notifiedHistoryId > lastHistoryId);
    }

    /** @return false si ya se está sincronizando o si Google no da permiso */
    public boolean startSync(Instant now) {
        if (!canSync() || (syncingUntil != null && syncingUntil.isAfter(now))) return false;
        syncingUntil = now.plus(SYNC_LEASE);
        return true;
    }

    /** @param historyId hasta dónde se ha leído */
    public void finishSync(Long historyId, Instant now) {
        syncingUntil = null;
        if (historyId != null && (lastHistoryId == null || historyId > lastHistoryId)) lastHistoryId = historyId;
        lastSyncedAt = now;
        lastError = null;
        if (canSync()) status = GmailStatus.CONNECTED;
    }

    /** La posición no avanza: lo que falta se vuelve a pedir. */
    public void failSync(GmailSyncFailure failure) {
        syncingUntil = null;
        lastError = failure;
        if (failure == GmailSyncFailure.AUTHORIZATION_LOST) status = GmailStatus.EXPIRED;
        else if (canSync()) status = GmailStatus.ERROR;
    }

    public void watchedUntil(Instant expiresAt) {
        watchExpiresAt = expiresAt;
    }

    public boolean needsWatch(Instant limit) {
        return canSync() && (watchExpiresAt == null || watchExpiresAt.isBefore(limit));
    }
}
