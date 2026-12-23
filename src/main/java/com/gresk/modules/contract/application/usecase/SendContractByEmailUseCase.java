package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.domain.exception.ContractNotFoundException;
import com.gresk.modules.contract.domain.exception.ContractNotOwnedException;
import com.gresk.modules.contract.domain.exception.InvalidContractStatusTransitionException;
import com.gresk.modules.contract.domain.model.AuditTrailEntry;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.shared.domain.id.ContractId;
import com.gresk.modules.contract.domain.model.ContractStatus;
import com.gresk.modules.contract.domain.model.valueobject.AuditAction;
import com.gresk.modules.contract.domain.port.out.AuditTrailRepositoryPort;
import com.gresk.modules.contract.domain.port.out.ContractRepositoryPort;
import com.gresk.modules.contract.domain.service.ContractHistory;
import com.gresk.modules.contract.domain.port.out.ContractPdfPort;
import com.gresk.modules.email.api.MailAttachment;
import com.gresk.modules.email.api.PromoterMailboxApi;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.share.DocumentDelivery;
import com.gresk.shared.domain.share.ShareLinks;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * Envía el contrato desde el buzón de la promotora. Un borrador pasa a «enviado»; si Gmail falla,
 * la transacción se deshace y el contrato queda como estaba.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class SendContractByEmailUseCase {

    private final ContractRepositoryPort   contractRepository;
    private final ContractPdfPort     pdf;
    private final ShareLinks               shareLinks;
    private final PromoterMailboxApi       mailbox;
    private final ContractHistory          history;
    private final AuditTrailRepositoryPort auditTrail;

    @Value("${gresk.frontend.public-url}")
    private String publicUrl;

    public Contract execute(String contractId, String promoterId, DocumentDelivery delivery) {
        Contract contract = contractRepository.findById(ContractId.of(contractId))
                .orElseThrow(() -> new ContractNotFoundException(contractId));
        if (!contract.getPromoterId().equals(PromoterId.of(promoterId))) {
            throw new ContractNotOwnedException();
        }
        if (contract.getStatus() == ContractStatus.CANCELLED || contract.getStatus() == ContractStatus.VOIDED) {
            throw new InvalidContractStatusTransitionException("Un contrato cancelado no se envía");
        }
        boolean wasDraft = contract.getStatus() == ContractStatus.DRAFT;
        if (wasDraft) contract.send();

        String message = delivery.message();
        if (delivery.includeLink()) {
            String token = shareLinks.open(contract, delivery.expiresInDays());
            message += "\n\nPuedes ver el contrato aquí: " + publicUrl + "/contracts/public/" + token;
        }
        List<MailAttachment> attachments = delivery.attachPdf()
                ? List.of(new MailAttachment(
                        "contrato-" + contract.getReferenceNumber() + ".pdf", "application/pdf", pdf.generate(contract)))
                : List.of();

        Contract saved = contractRepository.save(contract);
        if (wasDraft) history.record(saved, AuditAction.MARKED_SENT, promoterId);
        auditTrail.append(AuditTrailEntry.record(saved.getId(), AuditAction.SENT_BY_EMAIL, promoterId,
                null, null, Map.of("to", delivery.to()), null));
        // Lo último: si algo anterior falla, no sale ningún correo.
        mailbox.send(saved.getPromoterId().value(), delivery.to(), delivery.subject(), message, attachments);
        return saved;
    }
}
