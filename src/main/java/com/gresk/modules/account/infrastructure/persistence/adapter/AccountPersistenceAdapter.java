package com.gresk.modules.account.infrastructure.persistence.adapter;

import com.gresk.modules.account.domain.exception.AccountAlreadyExistsException;
import com.gresk.modules.account.domain.model.Account;
import com.gresk.modules.account.domain.port.out.AccountRepository;
import com.gresk.modules.account.infrastructure.persistence.entity.AccountEntity;
import com.gresk.modules.account.infrastructure.persistence.mapper.AccountEntityMapper;
import com.gresk.modules.account.infrastructure.persistence.repository.AccountJpaRepository;
import com.gresk.shared.domain.id.AccountId;
import com.gresk.shared.domain.valueobject.Email;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccountPersistenceAdapter implements AccountRepository {

    private static final String UNIQUE_EMAIL = "uq_accounts_email";

    private final AccountJpaRepository jpa;
    private final AccountEntityMapper mapper;

    @Override
    @Transactional
    public void save(Account account) {
        Optional<AccountEntity> existing = jpa.findById(account.getId().value());
        if (existing.isPresent()) existing.get().updateStatus(account.getStatus());
        else insert(mapper.toEntity(account));
    }

    /** Dos registros a la vez con el mismo email pasan los dos la comprobación previa: aquí se queda uno fuera. */
    private void insert(AccountEntity account) {
        try {
            jpa.saveAndFlush(account);
        } catch (DataIntegrityViolationException e) {
            if (e.getCause() instanceof ConstraintViolationException violation
                    && UNIQUE_EMAIL.equals(violation.getConstraintName())) {
                throw new AccountAlreadyExistsException();
            }
            throw e;
        }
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
