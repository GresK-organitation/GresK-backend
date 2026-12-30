package com.gresk.modules.account.application.usecase;

import com.gresk.modules.account.api.AccountApi;
import com.gresk.modules.account.domain.exception.AccountNotFoundException;
import com.gresk.modules.account.domain.model.Account;
import com.gresk.modules.account.domain.port.out.AccountRepository;
import com.gresk.shared.domain.AccountStatus;
import com.gresk.shared.domain.id.AccountId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccountQueryService implements AccountApi {

    private final AccountRepository accounts;

    @Override
    public AccountStatus statusOf(UUID accountId) {
        return accounts.findById(AccountId.of(accountId))
                .map(Account::getStatus)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
    }
}
