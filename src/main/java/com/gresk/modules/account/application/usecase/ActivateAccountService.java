package com.gresk.modules.account.application.usecase;

import com.gresk.modules.account.application.port.in.ActivateAccountUseCase;
import com.gresk.modules.account.domain.exception.AccountNotFoundException;
import com.gresk.modules.account.domain.model.Account;
import com.gresk.modules.account.domain.port.out.AccountRepository;
import com.gresk.shared.domain.id.AccountId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ActivateAccountService implements ActivateAccountUseCase {

    private final AccountRepository accounts;

    @Override
    @Transactional
    public void execute(UUID accountId) {
        Account account = accounts.findById(AccountId.of(accountId))
                .orElseThrow(() -> new AccountNotFoundException(accountId));
        account.activate();
        accounts.save(account);
    }
}
