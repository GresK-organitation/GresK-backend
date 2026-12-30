package com.gresk.modules.account.application.usecase;

import com.gresk.modules.account.api.event.PromoterRegisteredEvent;
import com.gresk.modules.account.application.command.RegisterPromoterAccountCommand;
import com.gresk.modules.account.application.port.in.RegisterPromoterAccountUseCase;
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
public class RegisterPromoterAccountService implements RegisterPromoterAccountUseCase {

    private static final String LOGOS = "promoters/logos";

    private final AccountRegistrar registrar;

    @Override
    @Timed("gresk.usecase")
    public AccountId execute(RegisterPromoterAccountCommand command) {
        return registrar.register(command.email(), command.rawPassword(), command.logo(), LOGOS, new AccountRegistrar.Registration() {
            @Override
            public Account account(Email email, String passwordHash) {
                return Account.registerPromoter(email, passwordHash);
            }

            @Override
            public Object profileEvent(Account account, AssetId logo) {
                return new PromoterRegisteredEvent(account.getId().value(), account.getEmail().value(), command.companyName(),
                        command.description(), command.street(), command.city(), command.country(),
                        command.musicalGenres(), logo.value(), command.phone(), command.website());
            }
        });
    }
}
