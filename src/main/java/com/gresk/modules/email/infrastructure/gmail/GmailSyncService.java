package com.gresk.modules.email.infrastructure.gmail;

import com.gresk.modules.email.domain.exception.GmailNotConnectedException;
import com.google.api.services.gmail.Gmail;
import com.gresk.modules.email.application.command.IngestEmailCommand;
import com.gresk.modules.email.application.command.StoreAttachmentCommand;
import com.gresk.modules.email.application.usecase.IngestEmailUseCase;
import com.gresk.modules.email.application.usecase.StoreEmailAttachmentUseCase;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.PromoterGmailToken;
import com.gresk.modules.email.domain.port.out.PromoterGmailTokenRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;

import java.math.BigInteger;
import java.util.List;

/**
 * Sincronización incremental tras una notificación Pub/Sub: descarga los
 * mensajes añadidos desde el último historyId conocido y los ingesta
 * (la deduplicación del ingest hace el proceso idempotente).
 * Asíncrono: el webhook debe responder a Google de inmediato.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GmailSyncService {

    private final PromoterGmailTokenRepositoryPort tokenRepository;
    private final GmailApiAdapter                  gmailApiAdapter;
    private final IngestEmailUseCase               ingestEmailUseCase;
    private final StoreEmailAttachmentUseCase      storeAttachment;

    /** Ingesta los N emails más recientes del promoter sin necesitar historyId (dev/test). */
    public int syncRecent(PromoterId promoterId, int maxMessages) {
        return tokenRepository.findByPromoterId(promoterId)
                .map(token -> {
                    Gmail gmail = gmailApiAdapter.clientFor(token);
                    List<String> ids = gmailApiAdapter.listRecentMessageIds(gmail, maxMessages);
                    int count = 0;
                    for (String messageId : ids) {
                        try {
                            if (ingestMessage(gmail, token, messageId)) count++;
                        } catch (Exception e) {
                            log.error("Manual sync: failed to ingest message {}: {}", messageId, e.getMessage());
                        }
                    }
                    log.info("Manual sync for promoter {}: {}/{} messages ingested",
                            promoterId.value(), count, ids.size());
                    return count;
                })
                .orElseThrow(() -> new GmailNotConnectedException("Conecta tu Gmail en Emails → Ajustes para poder sincronizarlo."));
    }

    @Async
    public void sync(String emailAddress, Long notifiedHistoryId) {
        tokenRepository.findByGmailAddress(emailAddress).ifPresentOrElse(
                token -> syncMailbox(token, notifiedHistoryId),
                () -> log.warn("Pub/Sub notification for unknown Gmail address {}", emailAddress));
    }

    private void syncMailbox(PromoterGmailToken token, Long notifiedHistoryId) {
        try {
            Long startHistoryId = token.getLastHistoryId() != null
                    ? token.getLastHistoryId()
                    : notifiedHistoryId;

            Gmail gmail = gmailApiAdapter.clientFor(token);
            List<String> messageIds = gmailApiAdapter.listNewMessageIds(
                    gmail, BigInteger.valueOf(startHistoryId));

            for (String messageId : messageIds) {
                try {
                    ingestMessage(gmail, token, messageId);
                } catch (Exception e) {
                    log.error("Failed to ingest Gmail message {}: {}", messageId, e.getMessage());
                }
            }

            token.trackHistory(notifiedHistoryId);
            tokenRepository.save(token);
            log.info("Gmail sync for {}: {} new messages", token.getGmailAddress(), messageIds.size());

        } catch (Exception e) {
            // El historyId puede haber expirado (Gmail lo conserva ~1 semana):
            // se avanza el cursor y la siguiente notificación sincronizará desde ahí
            log.error("Gmail sync failed for {}: {}", token.getGmailAddress(), e.getMessage());
            token.trackHistory(notifiedHistoryId);
            tokenRepository.save(token);
        }
    }

    /**
     * Ingesta un mensaje y guarda sus adjuntos. Un fallo en un adjunto no tumba el correo, y como
     * se deduplica por (email, parte MIME), volver a sincronizar recupera los que faltaran.
     *
     * @return false si el mensaje se ignoró (borrador de Gmail)
     */
    private boolean ingestMessage(Gmail gmail, PromoterGmailToken token, String messageId) {
        GmailApiAdapter.FetchedMessage fetched = gmailApiAdapter.fetchMessageWithAttachments(
                gmail, token.getPromoterId().value(), messageId);
        if (fetched == null) return false;

        EmailMessage email = ingestEmailUseCase.execute(fetched.command());
        for (GmailApiAdapter.AttachmentRef ref : fetched.attachments()) {
            try {
                byte[] content = gmailApiAdapter.downloadAttachment(gmail, messageId, ref.attachmentId());
                storeAttachment.execute(new StoreAttachmentCommand(
                        email.getId().value(), ref.partId(), ref.filename(), ref.mimeType(), content));
            } catch (Exception e) {
                log.error("Failed to store attachment '{}' of Gmail message {}: {}",
                        ref.filename(), messageId, e.getMessage());
            }
        }
        return true;
    }
}
