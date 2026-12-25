package com.gresk.modules.account.application.usecase;

import com.gresk.modules.account.domain.exception.AccountAlreadyExistsException;
import com.gresk.modules.account.domain.model.Account;
import com.gresk.modules.account.domain.port.out.AccountRepository;
import com.gresk.modules.account.domain.port.out.PasswordHasherPort;
import com.gresk.modules.account.domain.service.PasswordPolicy;
import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.id.AccountId;
import com.gresk.shared.domain.port.out.ImageStoragePort;
import com.gresk.shared.domain.valueobject.AssetId;
import com.gresk.shared.domain.valueobject.Email;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionOperations;


/**
 * Lo común a los dos registros. Queda todo (cuenta, perfil e imagen) o nada:
 *
 * <ul>
 *   <li>La cuenta y el perfil se guardan en la misma transacción: quien escucha el evento lo hace en ella.</li>
 *   <li>La imagen se sube antes y fuera de la transacción, para no retener una conexión; si la transacción falla,
 *       se borra.</li>
 * </ul>
 */
@Component
@RequiredArgsConstructor
class AccountRegistrar {

    private final AccountRepository accounts;
    private final PasswordHasherPort passwordHasher;
    private final PasswordPolicy passwordPolicy;
    private final ImageStoragePort images;
    private final ApplicationEventPublisher events;
    private final TransactionOperations transaction;

    /** Lo que cambia entre un fan y una promotora. */
    interface Registration {

        Account account(Email email, String passwordHash);

        /** El evento que crea el perfil. */
        Object profileEvent(Account account, AssetId image);
    }

    AccountId register(String rawEmail, String rawPassword, FileUpload image, String imageFolder, Registration registration) {
        Email email = Email.of(rawEmail);
        if (accounts.existsByEmail(email)) throw new AccountAlreadyExistsException();
        passwordPolicy.check(rawPassword, email);
        Account account = registration.account(email, passwordHasher.hash(rawPassword));

        if (image == null || image.isEmpty()) return save(account, registration, AssetId.of(null));
        return images.uploadThen(image, imageFolder, assetId -> save(account, registration, assetId));
    }

    private AccountId save(Account account, Registration registration, AssetId image) {
        transaction.executeWithoutResult(status -> {
            accounts.save(account);
            events.publishEvent(registration.profileEvent(account, image));
        });
        return account.getId();
    }
}
