package com.gresk.modules.agenda.infrastructure.persistence.adapter;

import com.gresk.modules.agenda.domain.model.CalendarSyncAccount;
import com.gresk.modules.agenda.domain.model.CalendarSyncAccountId;
import com.gresk.modules.agenda.domain.model.valueobject.CalendarProvider;
import com.gresk.modules.agenda.domain.model.valueobject.SyncStatus;
import com.gresk.modules.agenda.domain.port.out.CalendarSyncAccountRepository;
import com.gresk.modules.agenda.infrastructure.persistence.entity.CalendarSyncAccountEntity;
import com.gresk.modules.agenda.infrastructure.persistence.mapper.CalendarSyncAccountEntityMapper;
import com.gresk.modules.agenda.infrastructure.persistence.repository.CalendarSyncAccountJpaRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CalendarSyncAccountPersistenceAdapter implements CalendarSyncAccountRepository {

    private final CalendarSyncAccountJpaRepository jpa;
    private final CalendarSyncAccountEntityMapper mapper;

    @Override
    @Transactional
    public CalendarSyncAccount save(CalendarSyncAccount account) {
        CalendarSyncAccountEntity changed = mapper.toEntity(account);
        CalendarSyncAccountEntity saved = jpa.findById(changed.getId()).orElseGet(() -> jpa.save(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<CalendarSyncAccount> findById(CalendarSyncAccountId id) {
        return jpa.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    @Transactional
    public Optional<CalendarSyncAccount> findByIdForUpdate(CalendarSyncAccountId id) {
        return jpa.findByIdForUpdate(id.value()).map(mapper::toDomain);
    }

    @Override
    public Optional<CalendarSyncAccount> findByPromoterAndProvider(PromoterId promoterId, CalendarProvider provider) {
        return jpa.findFirstByPromoterIdAndProviderOrderByCreatedAtDesc(promoterId.value(), provider).map(mapper::toDomain);
    }

    @Override
    public List<CalendarSyncAccount> findByPromoter(PromoterId promoterId) {
        return jpa.findByPromoterIdOrderByCreatedAt(promoterId.value()).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<CalendarSyncAccountId> findSyncable() {
        return jpa.findIdsByStatusIn(List.of(SyncStatus.CONNECTED, SyncStatus.ERROR)).stream().map(CalendarSyncAccountId::new).toList();
    }

    @Override
    public Optional<CalendarSyncAccount> findByWatchChannel(CalendarProvider provider, String channelId) {
        return (provider == CalendarProvider.GOOGLE ? jpa.findByWatchChannelId(channelId) : jpa.findByMsSubscriptionId(channelId))
                .map(mapper::toDomain);
    }
}
