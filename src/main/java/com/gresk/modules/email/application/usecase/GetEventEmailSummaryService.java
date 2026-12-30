package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.dto.EventEmailSummary;
import com.gresk.modules.email.application.port.in.GetEventEmailSummaryUseCase;
import com.gresk.modules.email.domain.model.EmailEntityRecord;
import com.gresk.modules.email.domain.model.EmailRiderVersion;
import com.gresk.modules.email.domain.model.valueobject.EventEmailStats;
import com.gresk.modules.email.domain.model.valueobject.ExtractedEntityType;
import com.gresk.modules.email.domain.port.out.EmailDraftReplyRepository;
import com.gresk.modules.email.domain.port.out.EmailEntityRecordRepository;
import com.gresk.modules.email.domain.port.out.EmailMessageRepository;
import com.gresk.modules.email.domain.port.out.EmailRiderVersionRepository;
import com.gresk.modules.event.api.EventApi;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class GetEventEmailSummaryService implements GetEventEmailSummaryUseCase {

    private static final Set<ExtractedEntityType> KEY_TYPES = Set.of(ExtractedEntityType.AMOUNT, ExtractedEntityType.DATE,
            ExtractedEntityType.ARTIST_NAME, ExtractedEntityType.VENUE_NAME, ExtractedEntityType.CONTACT_NAME);

    private final EmailMessageRepository emails;
    private final EmailEntityRecordRepository entities;
    private final EmailRiderVersionRepository riders;
    private final EmailDraftReplyRepository drafts;
    private final EventApi events;

    @Override
    public EventEmailSummary execute(UUID eventId, UUID promoterId) {
        String eventName = events.getOwned(eventId, promoterId).title();
        PromoterId promoter = PromoterId.of(promoterId);
        EventEmailStats stats = emails.countByEvent(eventId, promoter);
        List<EmailEntityRecord> found = entities.findByEvent(eventId, promoter);
        List<EmailEntityRecord> pending = found.stream().filter(EmailEntityRecord::isPending).toList();
        Optional<EmailRiderVersion> rider = riders.findActive(eventId);

        Map<String, Integer> counts = new LinkedHashMap<>();
        stats.byClassification().forEach((classification, count) -> counts.put(classification.name(), count));
        return new EventEmailSummary(eventId, eventName, stats.emailCount(), stats.lastEmailAt(), pending.size(), counts, keyEntities(found),
                rider.map(EmailRiderVersion::getVersionNumber).orElse(null), rider.map(EmailRiderVersion::getCreatedAt).orElse(null),
                pending.stream().filter(entity -> entity.getEntityType() == ExtractedEntityType.RIDER_ITEM).map(EmailEntityRecord::getEntityValue).toList(),
                drafts.countPendingByEvent(eventId, promoter));
    }

    /** Si el mismo dato sale en varios correos, vale el del más reciente. */
    private static Map<String, String> keyEntities(List<EmailEntityRecord> found) {
        Map<String, String> values = new LinkedHashMap<>();
        for (EmailEntityRecord entity : found) {
            if (!KEY_TYPES.contains(entity.getEntityType())) continue;
            String key = entity.getEntityKey() != null ? entity.getEntityKey() : entity.getEntityType().name().toLowerCase(Locale.ROOT);
            values.put(key, entity.getEntityValue());
        }
        return values;
    }
}
