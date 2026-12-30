package com.gresk.modules.artist.application.usecase.documents;

import com.gresk.modules.artist.application.port.in.documents.CheckDocumentExpiryUseCase;
import com.gresk.modules.artist.domain.model.documents.DocumentExpiryAlert;
import com.gresk.modules.artist.domain.model.roster.BandMemberId;
import com.gresk.modules.artist.domain.port.out.documents.DocumentExpiryAlertRepository;
import com.gresk.modules.artist.domain.port.out.roster.BandMemberRepository;
import com.gresk.modules.promoter.api.PromoterApi;
import com.gresk.shared.domain.port.out.SystemEmailPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionOperations;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

/**
 * Un aviso por documento y fecha de caducidad, así que repetir el job no avisa dos veces. Cada músico va en su propia
 * transacción, y los emails salen después de guardar: si uno no se puede enviar, el aviso ya está en el panel.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CheckDocumentExpiryService implements CheckDocumentExpiryUseCase {

    private static final int WARNING_DAYS = 90;
    private static final ZoneId ZONE = ZoneId.of("Europe/Madrid");

    private final BandMemberRepository members;
    private final DocumentExpiryAlertRepository alerts;
    private final PromoterApi promoters;
    private final SystemEmailPort emails;
    private final TransactionOperations transaction;

    @Override
    public void execute() {
        LocalDate today = LocalDate.now(ZONE);
        LocalDate limit = today.plusDays(WARNING_DAYS);
        int created = 0;
        for (BandMemberId id : members.findIdsWithDocumentsExpiringBy(limit)) {
            try {
                List<DocumentExpiryAlert> saved = transaction.execute(status -> createAlerts(id, today, limit));
                saved.forEach(this::notifyByEmail);
                created += saved.size();
            } catch (RuntimeException e) {   // un músico con problemas no deja sin aviso a los demás
                log.error("Document expiry check failed for band member {}", id.value(), e);
            }
        }
        log.info("Document expiry check finished: {} new alert(s)", created);
    }

    private List<DocumentExpiryAlert> createAlerts(BandMemberId id, LocalDate today, LocalDate limit) {
        return members.findById(id).stream()
                .flatMap(member -> member.documentsExpiringBy(limit).stream()
                        .filter(document -> !alerts.existsFor(id, document.type(), document.expiryDate()))
                        .map(document -> alerts.save(DocumentExpiryAlert.of(member, document, today))))
                .toList();
    }

    private void notifyByEmail(DocumentExpiryAlert alert) {
        try {
            promoters.find(alert.getPromoterId().value()).ifPresent(promoter ->
                    emails.send(promoter.email(), "Documento próximo a caducar", alert.getMessage()));
        } catch (RuntimeException e) {   // el aviso ya está guardado: el email es un extra
            log.warn("Could not email document expiry alert {}", alert.getId().value(), e);
        }
    }
}
