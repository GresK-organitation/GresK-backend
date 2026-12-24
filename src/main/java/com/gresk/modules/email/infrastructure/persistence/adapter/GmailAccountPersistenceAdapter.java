package com.gresk.modules.email.infrastructure.persistence.adapter;

import com.gresk.modules.email.domain.model.GmailAccount;
import com.gresk.modules.email.domain.model.valueobject.GmailStatus;
import com.gresk.modules.email.domain.port.out.GmailAccountRepository;
import com.gresk.modules.email.infrastructure.persistence.entity.GmailAccountEntity;
import com.gresk.modules.email.infrastructure.persistence.mapper.GmailAccountEntityMapper;
import com.gresk.modules.email.infrastructure.persistence.repository.GmailAccountJpaRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GmailAccountPersistenceAdapter implements GmailAccountRepository {

    private final GmailAccountJpaRepository jpa;
    private final GmailAccountEntityMapper mapper;

    @Override
    @Transactional
    public GmailAccount save(GmailAccount account) {
        GmailAccountEntity changed = mapper.toEntity(account);
        GmailAccountEntity saved = jpa.findById(changed.getPromoterId()).orElseGet(() -> jpa.save(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<GmailAccount> findByPromoterId(PromoterId promoterId) {
        return jpa.findById(promoterId.value()).map(mapper::toDomain);
    }

    @Override
    @Transactional
    public Optional<GmailAccount> findByPromoterIdForUpdate(PromoterId promoterId) {
        return jpa.findByIdForUpdate(promoterId.value()).map(mapper::toDomain);
    }

    @Override
    public List<GmailAccount> findByAddress(String gmailAddress) {
        return jpa.findByAddress(gmailAddress).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<GmailAccount> findActive() {
        return jpa.findByStatusNot(GmailStatus.EXPIRED).stream().map(mapper::toDomain).filter(GmailAccount::canSync).toList();
    }

    @Override
    @Transactional
    public void delete(PromoterId promoterId) {
        jpa.deleteById(promoterId.value());
    }
}
