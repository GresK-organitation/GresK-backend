package com.gresk.modules.email.infrastructure.persistence.adapter;

import com.gresk.modules.email.domain.model.EmailEntityRecord;
import com.gresk.modules.email.domain.port.out.EmailEntityRecordRepository;
import com.gresk.modules.email.infrastructure.persistence.mapper.EmailEntityRecordEntityMapper;
import com.gresk.modules.email.infrastructure.persistence.repository.EmailEntityRecordJpaRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmailEntityRecordPersistenceAdapter implements EmailEntityRecordRepository {

    private final EmailEntityRecordJpaRepository jpa;
    private final EmailEntityRecordEntityMapper mapper;

    @Override
    @Transactional
    public void saveAll(List<EmailEntityRecord> records) {
        jpa.saveAll(records.stream().map(mapper::toEntity).toList());
    }

    @Override
    public List<EmailEntityRecord> findByEvent(UUID eventId, PromoterId promoterId) {
        return jpa.findByEvent(eventId, promoterId.value()).stream().map(mapper::toDomain).toList();
    }
}
