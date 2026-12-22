package com.gresk.modules.account.infrastructure.persistence.adapter;

import com.gresk.modules.account.domain.model.Account;
import com.gresk.modules.account.domain.port.out.AccountRepository;
import com.gresk.modules.account.infrastructure.persistence.entity.AccountEntity;
import com.gresk.modules.account.infrastructure.persistence.mapper.AccountEntityMapper;
import com.gresk.modules.account.infrastructure.persistence.repository.AccountJpaRepository;
import com.gresk.shared.domain.id.AccountId;
import com.gresk.shared.domain.valueobject.Email;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccountPersistenceAdapter implements AccountRepository {

    private final AccountJpaRepository jpa;
    private final AccountEntityMapper mapper;

    @Override
    @Transactional
    public void save(Account account) {
        Optional<AccountEntity> existing = jpa.findById(account.getId().value());
        if (existing.isPresent()) existing.get().updateStatus(account.getStatus());
        else jpa.save(mapper.toEntity(account));
    }

    @Override
    public Optional<Account> findByEmail(Email email) {
        return jpa.findByEmail(email.value())
                .map(mapper::toDomain);
    }

    @Override
    public boolean existsByEmail(Email email) {
        return jpa.existsByEmail(email.value());
    }

    @Override
    public Optional<Account> findById(AccountId accountId) {
        return jpa.findById(accountId.value())
                .map(mapper::toDomain);
    }

    @Override
    @Transactional
    public Optional<Account> findByIdForUpdate(AccountId accountId) {
        return jpa.findWithLockById(accountId.value())
                .map(mapper::toDomain);
    }

    @Override
    @Transactional
    public void updatePasswordHash(AccountId accountId, String passwordHash) {
        jpa.updatePasswordHash(accountId.value(), passwordHash);
    }
}
