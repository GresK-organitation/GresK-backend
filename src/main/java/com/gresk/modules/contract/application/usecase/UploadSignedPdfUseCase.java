package com.gresk.modules.contract.application.usecase;

import com.gresk.shared.domain.exception.BusinessRuleException;
import com.gresk.modules.contract.domain.exception.ContractNotFoundException;
import com.gresk.modules.contract.domain.exception.ContractNotOwnedException;
import com.gresk.modules.contract.domain.exception.InvalidContractStatusTransitionException;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.ContractId;
import com.gresk.modules.contract.domain.model.ContractStatus;
import com.gresk.modules.contract.domain.model.valueobject.AuditAction;
import com.gresk.modules.contract.domain.port.out.ContractRepositoryPort;
import com.gresk.modules.contract.domain.service.ContractHistory;
import com.gresk.modules.email.application.service.AttachmentScreeningService;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.shared.domain.port.out.FileStoragePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

/**
 * El contrato se firma fuera de la app y se sube el PDF. Si estaba pendiente de firma, subirlo lo
 * marca como firmado.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class UploadSignedPdfUseCase {

    private static final int MAX_BYTES = 15 * 1024 * 1024;
    private static final String KEY_PREFIX = "signed-contracts/";
    private static final Set<ContractStatus> PENDING = EnumSet.of(ContractStatus.SENT, ContractStatus.DELIVERED);
    private static final Set<ContractStatus> SIGNED = EnumSet.of(ContractStatus.SIGNED, ContractStatus.ARCHIVED);

    private final ContractRepositoryPort     contractRepository;
    private final FileStoragePort            storage;
    private final AttachmentScreeningService screening;
    private final SignContractUseCase        sign;
    private final ContractHistory            history;

    public Contract execute(String contractId, String promoterId, byte[] content) {
        Contract contract = owned(contractId, promoterId);
        boolean pending = PENDING.contains(contract.getStatus());
        if (!pending && !SIGNED.contains(contract.getStatus())) {
            throw new InvalidContractStatusTransitionException(
                    "Marca antes el contrato como enviado: el PDF firmado se sube cuando está pendiente de firma o firmado");
        }
        if (content.length > MAX_BYTES) throw new BusinessRuleException("INVALID_SIGNED_PDF", "El PDF no puede pesar más de 15 MB");
        var verdict = screening.screen("contrato-firmado.pdf", content);
        if (!verdict.allowed()) throw new BusinessRuleException("INVALID_SIGNED_PDF", verdict.reason());

        String previous = contract.getSignedPdfAssetId();
        String key = KEY_PREFIX + promoterId + "/" + contractId + "/" + UUID.randomUUID() + ".pdf";
        storage.put(key, content, "application/pdf");

        if (pending) contract = sign.execute(contractId, promoterId);
        contract.withSignedPdfAssetId(key);
        history.record(contract, AuditAction.SIGNED_PDF_UPLOADED, promoterId);
        Contract saved = contractRepository.save(contract);
        if (previous != null && previous.startsWith(KEY_PREFIX)) storage.delete(previous);
        return saved;
    }

    /** Enlace temporal para descargar el PDF firmado. */
    @Transactional(readOnly = true)
    public String downloadUrl(String contractId, String promoterId) {
        Contract contract = owned(contractId, promoterId);
        String key = contract.getSignedPdfAssetId();
        if (key == null || !key.startsWith(KEY_PREFIX)) {
            throw new ContractNotFoundException("sin PDF firmado: " + contractId);
        }
        return storage.signedDownloadUrl(key, contract.getReferenceNumber() + "-firmado.pdf", Duration.ofMinutes(5)).url();
    }

    private Contract owned(String contractId, String promoterId) {
        Contract contract = contractRepository.findById(ContractId.of(contractId))
                .orElseThrow(() -> new ContractNotFoundException(contractId));
        if (!contract.getPromoterId().equals(PromoterId.of(promoterId))) {
            throw new ContractNotOwnedException();
        }
        return contract;
    }
}
