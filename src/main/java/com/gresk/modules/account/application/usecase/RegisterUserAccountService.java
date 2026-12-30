package com.gresk.modules.account.application.usecase;

import com.gresk.modules.account.api.event.UserRegisteredEvent;
import com.gresk.modules.account.application.command.RegisterUserAccountCommand;
import com.gresk.modules.account.application.port.in.RegisterUserAccountUseCase;
import com.gresk.modules.account.domain.model.Account;
import com.gresk.shared.domain.id.AccountId;
import com.gresk.shared.domain.valueobject.AssetId;
import com.gresk.shared.domain.valueobject.Email;
import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Sin transacción propia: la abre {@link AccountRegistrar} cuando la imagen ya está subida. */
@Service
@RequiredArgsConstructor
public class RegisterUserAccountService implements RegisterUserAccountUseCase {

    private static final String AVATARS = "users/avatars";

    private final AccountRegistrar registrar;

    @Override
    @Timed("gresk.usecase")
    public AccountId execute(RegisterUserAccountCommand command) {
        return registrar.register(command.email(), command.rawPassword(), command.avatar(), AVATARS, new AccountRegistrar.Registration() {
            @Override
            public Account account(Email email, String passwordHash) {
                return Account.registerFan(email, passwordHash);
            }

            @Override
            public Object profileEvent(Account account, AssetId avatar) {
                return new UserRegisteredEvent(account.getId().value(), account.getEmail().value(), command.name(),
                        command.description(), command.city(), command.musicGenres(), avatar.value());
            }
        });
    }
}
