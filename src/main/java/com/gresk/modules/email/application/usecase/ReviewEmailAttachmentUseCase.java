package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.domain.exception.EmailMessageNotFoundException;
import com.gresk.modules.email.domain.exception.InvalidEmailStateException;
import com.gresk.modules.email.domain.model.AttachmentKind;
import com.gresk.modules.email.domain.model.EmailAttachment;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.port.out.EmailAttachmentRepositoryPort;
import com.gresk.modules.email.domain.port.out.EmailMessageRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Validación de un adjunto por la promotora. Aceptar exige que el email ya esté vinculado a una
 * producción (el documento pasa a formar parte de su ficha); rechazar no tiene condiciones.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class ReviewEmailAttachmentUseCase {

    private final GetEmailAttachmentUseCase     getAttachment;
    private final EmailAttachmentRepositoryPort repository;
    private final EmailMessageRepositoryPort    emailRepository;

    public EmailAttachment accept(UUID attachmentId, UUID promoterId, AttachmentKind correctedKind) {
        EmailAttachment attachment = getAttachment.execute(attachmentId, promoterId);
        EmailMessage email = emailRepository.findById(attachment.getEmailId())
                .orElseThrow(() -> new EmailMessageNotFoundException(attachment.getEmailId()));
        if (email.getShowId() == null) {
            throw new InvalidEmailStateException(
                    "Vincula el email a una producción antes de aceptar el documento.");
        }
        attachment.accept(correctedKind);
        return repository.save(attachment);
    }

    public EmailAttachment reject(UUID attachmentId, UUID promoterId) {
        EmailAttachment attachment = getAttachment.execute(attachmentId, promoterId);
        attachment.reject();
        return repository.save(attachment);
    }
}
