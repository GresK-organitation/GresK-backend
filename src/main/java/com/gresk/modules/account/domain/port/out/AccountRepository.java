package com.gresk.modules.account.domain.port.out;

import com.gresk.modules.account.domain.model.Account;
import com.gresk.shared.domain.id.AccountId;
import com.gresk.shared.domain.valueobject.Email;

import java.util.Optional;

/** Cuentas de acceso, con email único. */
public interface AccountRepository {

    /**
     * Guarda una cuenta nueva o el estado de una que ya existe.
     *
     * @throws com.gresk.modules.account.domain.exception.AccountAlreadyExistsException si el email ya tiene cuenta
     */
    void save(Account account);


    Optional<Account> findByEmail(Email email);

    boolean existsByEmail(Email email);

    Optional<Account> findById(AccountId accountId);

    /** Igual, pero nadie más puede leerla así ni modificarla hasta el final de la transacción. */
    Optional<Account> findByIdForUpdate(AccountId accountId);

    void updatePasswordHash(AccountId accountId, String passwordHash);
}
