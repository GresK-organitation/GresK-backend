package com.gresk.modules.account.application.usecase;

import com.gresk.modules.account.domain.model.Account;
import com.gresk.modules.account.domain.port.out.AccountRepository;
import com.gresk.shared.domain.AccountStatus;
import com.gresk.shared.domain.Role;
import com.gresk.shared.domain.id.AccountId;
import com.gresk.shared.domain.valueobject.Email;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

class InMemoryAccounts implements AccountRepository {

    private final Map<AccountId, Account> byId = new LinkedHashMap<>();

    Account given(String email, String hash, AccountStatus status) {
        Account account = Account.reconstitute(AccountId.generate(), Email.of(email), hash, Set.of(Role.USER), status, Instant.now());
        save(account);
        return account;
    }

    int count() {
        return byId.size();
    }

    @Override
    public void save(Account account) {
        byId.put(account.getId(), account);
    }

    @Override
    public Optional<Account> findByEmail(Email email) {
        return byId.values().stream().filter(account -> account.getEmail().equals(email)).findFirst();
    }

    @Override
    public boolean existsByEmail(Email email) {
        return findByEmail(email).isPresent();
    }

    @Override
    public Optional<Account> findById(AccountId accountId) {
        return Optional.ofNullable(byId.get(accountId));
    }

    @Override
    public Optional<Account> findByIdForUpdate(AccountId accountId) {
        return findById(accountId);
    }

    @Override
    public void updatePasswordHash(AccountId accountId, String passwordHash) {
        byId.computeIfPresent(accountId, (id, account) -> Account.reconstitute(
                id, account.getEmail(), passwordHash, account.getRoles(), account.getStatus(), account.getCreatedAt()));
    }
}
