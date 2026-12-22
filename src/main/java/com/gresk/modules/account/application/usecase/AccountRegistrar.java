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
import org.springframework.transaction.annotation.Transactional;


/** Lo común a los dos registros. */
@Component
@RequiredArgsConstructor
class AccountRegistrar {

    private final AccountRepository accounts;
    private final PasswordHasherPort passwordHasher;
    private final PasswordPolicy passwordPolicy;
    private final ImageStoragePort images;
    private final ApplicationEventPublisher events;

    /** Lo que cambia entre un fan y una promotora. */
    interface Registration {

        Account account(Email email, String passwordHash);

        /** El evento que crea el perfil. */
        Object profileEvent(Account account, AssetId image);
    }

    @Transactional
    public AccountId register(String rawEmail, String rawPassword, FileUpload image, String imageFolder, Registration registration) {
        Email email = Email.of(rawEmail);
        if (accounts.existsByEmail(email)) throw new AccountAlreadyExistsException();
        passwordPolicy.check(rawPassword, email);
        Account account = registration.account(email, passwordHasher.hash(rawPassword));

        AssetId assetId = image == null || image.isEmpty() ? AssetId.of(null) : images.upload(image, imageFolder);
        accounts.save(account);
        events.publishEvent(registration.profileEvent(account, assetId));
        return account.getId();
    }
}
