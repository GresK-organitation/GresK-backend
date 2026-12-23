package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.dto.ShowDocument;
import com.gresk.modules.email.domain.model.EmailAttachment;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.port.out.EmailAttachmentRepositoryPort;
import com.gresk.modules.email.domain.port.out.EmailMessageRepositoryPort;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.modules.show.api.ShowApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Documentos (adjuntos de emails) de una producción, con el email de origen de cada uno. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListShowDocumentsUseCase {

    private final EmailAttachmentRepositoryPort attachmentRepository;
    private final EmailMessageRepositoryPort    emailRepository;
    private final ShowApi shows;

    public List<ShowDocument> execute(UUID showId, UUID promoterId) {
        shows.get(showId, promoterId);   // 404 si no existe o es de otra promotora

        List<EmailAttachment> attachments = attachmentRepository.findByShowId(showId, PromoterId.of(promoterId));
        Map<UUID, EmailMessage> emails = new HashMap<>();
        for (EmailAttachment a : attachments) {
            emails.computeIfAbsent(a.getEmailId().value(),
                    id -> emailRepository.findById(a.getEmailId()).orElse(null));
        }
        return attachments.stream().map(a -> {
            EmailMessage email = emails.get(a.getEmailId().value());
            String sender = email == null ? null
                    : (email.getFromName() != null ? email.getFromName() : email.getFromAddress());
            return new ShowDocument(a, email != null ? email.getSubject() : null, sender);
        }).toList();
    }
}
