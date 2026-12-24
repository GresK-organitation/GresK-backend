package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.application.port.in.SignedPdfUseCase;
import com.gresk.modules.contract.domain.exception.InvalidSignedPdfException;
import com.gresk.modules.contract.domain.exception.SignedPdfNotFoundException;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.email.api.AttachmentScreeningApi;
import com.gresk.shared.domain.port.out.FileStoragePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

/** Sin transacción: el antivirus y el almacenamiento pueden tardar. */
@Slf4j
@Service
@RequiredArgsConstructor
public class SignedPdfService implements SignedPdfUseCase {

    private static final int MAX_BYTES = 15 * 1024 * 1024;
    private static final Duration DOWNLOAD_TTL = Duration.ofMinutes(5);

    private final OwnedContracts ownedContracts;
    private final SignedPdfAttacher attacher;
    private final AttachmentScreeningApi screening;
    private final FileStoragePort storage;

    @Override
    public Contract upload(UUID contractId, UUID promoterId, byte[] content) {
        Contract contract = ownedContracts.find(contractId, promoterId);
        contract.requireAcceptsSignedPdf();
        if (content.length > MAX_BYTES) throw new InvalidSignedPdfException("El PDF no puede pesar más de 15 MB.");
        screening.findProblem("contrato-firmado.pdf", content).ifPresent(problem -> {
            throw new InvalidSignedPdfException(problem);
        });
        String key = contract.newSignedPdfKey();
        storage.put(key, content, "application/pdf");
        SignedPdfAttacher.Attached attached = attach(contractId, promoterId, key);
        if (attached.replacedKey() != null) deleteQuietly(attached.replacedKey());
        return attached.contract();
    }

    @Override
    public String downloadUrl(UUID contractId, UUID promoterId) {
        Contract contract = ownedContracts.find(contractId, promoterId);
        if (!contract.hasSignedPdf()) throw new SignedPdfNotFoundException(contract.getId());
        return storage.signedDownloadUrl(contract.getSignedPdfKey(), contract.getReferenceNumber() + "-firmado.pdf", DOWNLOAD_TTL).url();
    }

    private SignedPdfAttacher.Attached attach(UUID contractId, UUID promoterId, String key) {
        try {
            return attacher.attach(contractId, promoterId, key);
        } catch (RuntimeException e) {
            deleteQuietly(key); // sin contrato que lo tenga, sobra
            throw e;
        }
    }

    /** Que quede un fichero suelto es preferible a decir que ha fallado algo que ya está guardado. */
    private void deleteQuietly(String key) {
        try {
            storage.delete(key);
        } catch (RuntimeException e) {
            log.warn("No se ha podido borrar el PDF firmado {}", key, e);
        }
    }
}
