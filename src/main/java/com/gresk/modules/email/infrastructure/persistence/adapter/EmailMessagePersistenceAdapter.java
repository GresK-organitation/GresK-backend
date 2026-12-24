package com.gresk.modules.email.infrastructure.persistence.adapter;

import com.gresk.shared.infrastructure.persistence.Pages;
import com.gresk.shared.domain.PageQuery;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.EmailMessageId;
import com.gresk.modules.email.domain.model.ProcessingStatus;
import com.gresk.modules.email.domain.port.out.EmailMessageRepository;
import com.gresk.modules.email.infrastructure.persistence.mapper.EmailMessageEntityMapper;
import com.gresk.modules.email.infrastructure.persistence.repository.EmailMessageJpaRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmailMessagePersistenceAdapter implements EmailMessageRepository {

    private final EmailMessageJpaRepository repo;
    private final EmailMessageEntityMapper        mapper;

    @Override
    @Transactional
    public EmailMessage save(EmailMessage message) {
        return mapper.toDomain(repo.save(mapper.toEntity(message)));
    }

    @Override
    public Optional<EmailMessage> findById(EmailMessageId id) {
        return repo.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public Optional<EmailMessage> findByExternalMessageId(String externalMessageId) {
        return repo.findByExternalMessageId(externalMessageId).map(mapper::toDomain);
    }

    @Override
    public List<EmailMessage> findByPromoterId(PromoterId promoterId) {
        return repo.findByPromoterIdOrderByReceivedAtDesc(promoterId.value())
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<EmailMessage> findByEventIdAndPromoterId(UUID eventId, PromoterId promoterId) {
        return repo.findByEventIdAndPromoterIdOrderByReceivedAtDesc(eventId, promoterId.value())
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<EmailMessage> findByEventIdAndPromoterId(UUID eventId, PromoterId promoterId, PageQuery page) {
        return repo.findByEventIdAndPromoterIdOrderByReceivedAtDesc(eventId, promoterId.value(),
                        Pages.toPageable(page))
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<EmailMessage> findByThread(PromoterId promoterId, String externalThreadId) {
        if (externalThreadId == null || externalThreadId.isBlank()) return List.of();
        return repo.findByPromoterIdAndExternalThreadIdOrderByReceivedAtAsc(promoterId.value(), externalThreadId)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean existsByExternalMessageId(String externalMessageId) {
        return repo.existsByExternalMessageId(externalMessageId);
    }

    @Override
    public List<EmailMessage> findFailedWithAttemptsLessThan(int maxAttempts) {
        return repo.findByProcessingStatusAndProcessingAttemptsLessThan(ProcessingStatus.FAILED, maxAttempts)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<EmailMessage> findFailedWithAttemptsAtLeast(int maxAttempts) {
        return repo.findByProcessingStatusAndProcessingAttemptsGreaterThanEqual(ProcessingStatus.FAILED, maxAttempts)
                .stream().map(mapper::toDomain).toList();
    }
}
