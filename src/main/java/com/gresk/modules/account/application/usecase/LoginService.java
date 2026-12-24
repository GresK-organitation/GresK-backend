package com.gresk.modules.account.application.usecase;

import com.gresk.modules.account.application.command.LoginCommand;
import com.gresk.modules.account.application.dto.Session;
import com.gresk.modules.account.application.port.in.LoginUseCase;
import com.gresk.modules.account.domain.exception.AccountNotAllowedException;
import com.gresk.modules.account.domain.exception.InvalidAccountCredentialsException;
import com.gresk.modules.account.domain.model.Account;
import com.gresk.modules.account.domain.port.out.AccountRepository;
import com.gresk.modules.account.domain.port.out.PasswordHasherPort;
import com.gresk.shared.domain.valueobject.Email;
import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Inicio de sesión. Sin transacción propia: BCrypt tarda a propósito y no debe retener una conexión.
 *
 * <p>Con la contraseña mal, la respuesta es la misma exista o no la cuenta. Solo quien la acierta se entera de que
 * está pendiente o suspendida.
 */
@Service
@RequiredArgsConstructor
public class LoginService implements LoginUseCase {

    private final AccountRepository accounts;
    private final PasswordHasherPort passwordHasher;
    private final SessionIssuer sessions;

    @Override
    @Timed("gresk.usecase")
    public Session execute(LoginCommand command) {
        Account account = accounts.findByEmail(new Email(command.email())).orElse(null);
        if (account == null) {
            passwordHasher.simulateMatch(command.rawPassword());
            throw new InvalidAccountCredentialsException();
        }
        if (!passwordHasher.matches(command.rawPassword(), account.getPasswordHash())) {
            throw new InvalidAccountCredentialsException();
        }
        switch (account.getStatus()) {
            case ACTIVE -> { }
            case PENDING -> throw AccountNotAllowedException.pendingApproval();
            case SUSPENDED -> throw AccountNotAllowedException.suspended();
            case DELETED -> throw new InvalidAccountCredentialsException();
        }
        if (passwordHasher.needsRehash(account.getPasswordHash())) {
            accounts.updatePasswordHash(account.getId(), passwordHasher.hash(command.rawPassword()));
        }
        return sessions.open(account, command.userAgent());
    }
}
