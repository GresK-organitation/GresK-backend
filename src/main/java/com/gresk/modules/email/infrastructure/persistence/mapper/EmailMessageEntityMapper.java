package com.gresk.modules.email.infrastructure.persistence.mapper;

import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.EmailMessageId;
import com.gresk.modules.email.domain.model.valueobject.EmailContent;
import com.gresk.modules.email.domain.model.valueobject.EmailLink;
import com.gresk.modules.email.infrastructure.persistence.entity.EmailMessageEntity;
import com.gresk.shared.domain.id.PromoterId;
import org.springframework.stereotype.Component;

@Component
public class EmailMessageEntityMapper {

    public EmailMessageEntity toEntity(EmailMessage source) {
        return EmailMessageEntity.builder()
                .id(source.getId().value())
                .promoterId(source.getPromoterId().value())
                .eventId(source.getLink().eventId())
                .showId(source.getLink().showId())
                .linkStatus(source.getLink().status())
                .externalMessageId(source.getExternalMessageId())
                .externalThreadId(source.getExternalThreadId())
                .direction(source.getDirection())
                .fromAddress(source.getContent().fromAddress())
                .fromName(source.getContent().fromName())
                .toAddresses(source.getContent().toAddresses())
                .subject(source.getContent().subject())
                .bodyText(source.getContent().bodyText())
                .bodyHtml(source.getContent().bodyHtml())
                .headers(source.getContent().headers())
                .attachmentNames(source.getContent().attachmentNames())
                .classification(source.getClassification())
                .classificationConfidence(source.getClassificationConfidence())
                .processingStatus(source.getProcessingStatus())
                .processingAttempts(source.getProcessingAttempts())
                .lastAttemptAt(source.getLastAttemptAt())
                .nextAttemptAt(source.getNextAttemptAt())
                .processedAt(source.getProcessedAt())
                .lastError(source.getLastError())
                .receivedAt(source.getReceivedAt())
                .createdAt(source.getCreatedAt())
                .build();
    }

    public EmailMessage toDomain(EmailMessageEntity entity) {
        return EmailMessage.reconstitute()
                .id(new EmailMessageId(entity.getId()))
                .promoterId(PromoterId.of(entity.getPromoterId()))
                .link(new EmailLink(entity.getLinkStatus(), entity.getShowId(), entity.getEventId()))
                .content(new EmailContent(entity.getFromAddress(), entity.getFromName(), entity.getToAddresses(), entity.getSubject(),
                        entity.getBodyText(), entity.getBodyHtml(), entity.getHeaders(), entity.getAttachmentNames()))
                .externalMessageId(entity.getExternalMessageId())
                .externalThreadId(entity.getExternalThreadId())
                .direction(entity.getDirection())
                .classification(entity.getClassification())
                .classificationConfidence(entity.getClassificationConfidence())
                .processingStatus(entity.getProcessingStatus())
                .processingAttempts(entity.getProcessingAttempts())
                .lastAttemptAt(entity.getLastAttemptAt())
                .nextAttemptAt(entity.getNextAttemptAt())
                .processedAt(entity.getProcessedAt())
                .lastError(entity.getLastError())
                .receivedAt(entity.getReceivedAt())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
