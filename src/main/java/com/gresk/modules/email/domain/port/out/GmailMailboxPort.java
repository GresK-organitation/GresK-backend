package com.gresk.modules.email.domain.port.out;

import com.gresk.modules.email.domain.exception.GmailHistoryExpiredException;
import com.gresk.modules.email.domain.exception.GmailNotConnectedException;
import com.gresk.modules.email.domain.exception.GmailUnavailableException;
import com.gresk.modules.email.domain.model.valueobject.GmailTokens;
import com.gresk.modules.email.domain.model.valueobject.IncomingEmail;
import com.gresk.modules.email.domain.model.valueobject.MailLabel;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Lee el buzón de una promotora. Todo llama a Gmail: fuera de una transacción. Falla con {@link GmailNotConnectedException} si Google ya no
 * acepta el permiso y con {@link GmailUnavailableException} si no contesta.
 */
public interface GmailMailboxPort {

    Profile profile(GmailTokens tokens);

    /** Las etiquetas que ha creado la promotora, no las de Gmail. */
    List<MailLabel> labels(GmailTokens tokens);

    /**
     * Los mensajes nuevos de las conversaciones con esa etiqueta y los que se han etiquetado desde entonces. De los demás no se pide nada
     * que diga de qué van.
     *
     * @throws GmailHistoryExpiredException si Gmail ya no guarda esa parte del historial
     */
    Changes changesSince(GmailTokens tokens, long historyId, String labelId);

    /** Los últimos mensajes con esa etiqueta, el más reciente primero. */
    List<String> recentMessageIds(GmailTokens tokens, String labelId, int max);

    /** Vacío si es un borrador de Gmail o ya no existe. */
    Optional<IncomingEmail> read(GmailTokens tokens, String messageId);

    byte[] download(GmailTokens tokens, String messageId, String attachmentId);

    /** Pide a Gmail que avise de cada mensaje. Vacío si los avisos no están configurados. */
    Optional<Instant> watch(GmailTokens tokens);

    void stopWatch(GmailTokens tokens);

    /** @param historyId posición actual del buzón */
    record Profile(String address, Long historyId) {}

    /** @param historyId hasta dónde llega lo leído */
    record Changes(List<String> messageIds, Long historyId) {}
}
