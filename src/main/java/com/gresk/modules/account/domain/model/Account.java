package com.gresk.modules.account.domain.model;

import com.gresk.modules.account.domain.exception.AccountAlreadyActiveException;
import com.gresk.modules.account.domain.exception.AccountNotActiveException;
import com.gresk.shared.domain.AccountStatus;
import com.gresk.shared.domain.Role;
import com.gresk.shared.domain.id.AccountId;
import com.gresk.shared.domain.valueobject.Email;

import java.time.Instant;
import java.util.Set;

/** Con qué se entra en GresK: email, contraseña, roles y estado. El perfil lo tienen {@code user} y {@code promoter}. */
public final class Account {

    private final AccountId id;
    private final Email email;
    private final String passwordHash;
    private final Set<Role> roles;
    private AccountStatus status;
    private final Instant createdAt;

    private Account(AccountId id, Email email, String passwordHash,
                    Set<Role> roles, AccountStatus status, Instant createdAt) {
        this.id = id;
        this.email = email;
        this.passwordHash = passwordHash;
        this.roles = roles;
        this.status = status;
        this.createdAt = createdAt;
    }

    /** Un fan entra en cuanto se registra. */
    public static Account registerFan(Email email, String passwordHash) {
        return new Account(AccountId.generate(), email, passwordHash, Set.of(Role.USER), AccountStatus.ACTIVE, Instant.now());
    }

    /** Una promotora espera a que un admin la apruebe. */
    public static Account registerPromoter(Email email, String passwordHash) {
        return new Account(AccountId.generate(), email, passwordHash, Set.of(Role.PROMOTER), AccountStatus.PENDING, Instant.now());
    }

    public static Account reconstitute(AccountId id, Email email, String passwordHash,
                                       Set<Role> roles, AccountStatus status, Instant createdAt) {
        return new Account(id, email, passwordHash, roles, status, createdAt);
    }

    /** Aprueba una cuenta pendiente o reactiva una suspendida. */
    public void activate() {
        if (status == AccountStatus.ACTIVE) throw new AccountAlreadyActiveException();
        status = AccountStatus.ACTIVE;
    }

    public void suspend() {
        if (status != AccountStatus.ACTIVE) throw new AccountNotActiveException();
        status = AccountStatus.SUSPENDED;
    }

    public AccountId getId() {
        return id;
    }

    public Email getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Set<Role> getRoles() {
        return roles;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
