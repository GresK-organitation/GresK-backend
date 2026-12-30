package com.gresk.modules.email.infrastructure.web.mapper;

import com.gresk.modules.email.application.dto.DraftDetail;
import com.gresk.modules.email.domain.model.EmailAttachment;
import com.gresk.modules.email.domain.model.EmailDraftReply;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.EmailRiderVersion;
import com.gresk.modules.email.domain.model.GmailAccount;
import com.gresk.modules.email.domain.model.ThreadNegotiation;
import com.gresk.modules.email.domain.model.valueobject.EmailContent;
import com.gresk.modules.email.domain.model.valueobject.EmailLink;
import com.gresk.modules.email.domain.model.valueobject.ShowDocument;
import com.gresk.modules.email.infrastructure.web.dto.DraftDetailResponse;
import com.gresk.modules.email.infrastructure.web.dto.DraftReplyResponse;
import com.gresk.modules.email.infrastructure.web.dto.EmailAttachmentResponse;
import com.gresk.modules.email.infrastructure.web.dto.EmailDetailResponse;
import com.gresk.modules.email.infrastructure.web.dto.EmailResponse;
import com.gresk.modules.email.infrastructure.web.dto.GmailLabelResponse;
import com.gresk.modules.email.infrastructure.web.dto.GmailStatusResponse;
import com.gresk.modules.email.infrastructure.web.dto.NegotiationResponse;
import com.gresk.modules.email.infrastructure.web.dto.RiderVersionResponse;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class EmailWebMapper {

    public EmailResponse toResponse(EmailMessage email) {
        EmailContent content = email.getContent();
        EmailLink link = email.getLink();
        return new EmailResponse(email.getId().value(), link.eventId(), link.showId(), link.status().name(), email.getExternalThreadId(),
                content.fromAddress(), content.fromName(), content.subject(), name(email.getClassification()), email.getClassificationConfidence(),
                email.getProcessingStatus().name(), email.getReceivedAt(), email.getProcessedAt(), email.getDirection().name());
    }

    public EmailDetailResponse toDetailResponse(EmailMessage email) {
        EmailContent content = email.getContent();
        EmailLink link = email.getLink();
        return new EmailDetailResponse(email.getId().value(), link.eventId(), link.showId(), link.status().name(), email.getExternalMessageId(),
                email.getExternalThreadId(), content.fromAddress(), content.fromName(), content.toAddresses(), content.subject(), content.bodyText(),
                content.bodyHtml(), name(email.getClassification()), email.getClassificationConfidence(), email.getProcessingStatus().name(),
                email.getReceivedAt(), email.getProcessedAt(), email.getDirection().name(), name(email.getLastError()));
    }

    public DraftReplyResponse toResponse(EmailDraftReply draft) {
        return new DraftReplyResponse(draft.getId().value(), draft.getEmailId().value(), draft.getDraftType(), draft.getSubject(), draft.getBody(),
                draft.getEditedBody(), draft.getStatus().name(), draft.getApprovedAt(), draft.getSentAt(), draft.getCreatedAt());
    }

    public DraftDetailResponse toResponse(DraftDetail detail) {
        return new DraftDetailResponse(toResponse(detail.draft()), toDetailResponse(detail.originalEmail()));
    }

    public RiderVersionResponse toResponse(EmailRiderVersion version) {
        return new RiderVersionResponse(version.getId().value(), version.getEventId(), version.getVersionNumber(),
                version.getSourceEmailId() == null ? null : version.getSourceEmailId().value(), version.getRiderData(), version.getDiffFromPrevious(),
                version.getCreatedBy().name(), version.getNotes(), version.getCreatedAt(), version.getConfirmedAt());
    }

    public EmailAttachmentResponse toResponse(EmailAttachment attachment) {
        return toResponse(new ShowDocument(attachment, null, null));
    }

    public EmailAttachmentResponse toResponse(ShowDocument document) {
        EmailAttachment attachment = document.attachment();
        return new EmailAttachmentResponse(attachment.getId().value(), attachment.getEmailId().value(), attachment.getFilename(), attachment.getMimeType(),
                attachment.getSizeBytes(), attachment.getKind().name(), attachment.getReviewStatus().name(), attachment.getReviewedAt(),
                attachment.getCreatedAt(), attachment.getBlockReason(), document.emailSubject(), document.sender());
    }

    public NegotiationResponse toResponse(ThreadNegotiation negotiation) {
        return new NegotiationResponse(negotiation.getThreadId(), negotiation.getSubject(), negotiation.getSummary(), negotiation.getStatus().name(),
                negotiation.getTerms().stream().map(term -> new NegotiationResponse.Term(term.key(), term.label(), term.value(), term.status(),
                        term.proposedBy(), term.sourceEmailId(), term.updatedAt())).toList(),
                negotiation.getChanges().stream().map(change -> new NegotiationResponse.Change(change.termKey(), change.label(), change.from(),
                        change.to(), change.emailId(), change.at(), change.note())).toList(),
                negotiation.getOpenPoints(), negotiation.getMessageCount(), negotiation.getLastEmailId(), negotiation.getLastEmailAt(),
                negotiation.getUpdatedAt());
    }

    /** Sin cuenta, todo null y {@code connected} a false. */
    public GmailStatusResponse toResponse(Optional<GmailAccount> account) {
        return account.map(gmail -> new GmailStatusResponse(gmail.canSync(), gmail.getGmailAddress(), gmail.getStatus().name(),
                name(gmail.getLastError()), gmail.getLastSyncedAt(), GmailLabelResponse.from(gmail.getLabel())))
                .orElseGet(() -> new GmailStatusResponse(false, null, null, null, null, null));
    }

    private static String name(Enum<?> value) {
        return value == null ? null : value.name();
    }
}
