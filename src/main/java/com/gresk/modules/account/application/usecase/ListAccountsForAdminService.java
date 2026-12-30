package com.gresk.modules.account.application.usecase;

import com.gresk.modules.account.application.port.in.ListAccountsForAdminUseCase;
import com.gresk.modules.account.application.query.ListAccountsQuery;
import com.gresk.modules.account.domain.model.AccountSummary;
import com.gresk.modules.account.domain.port.out.AccountDirectoryPort;
import com.gresk.shared.domain.AccountStatus;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.exception.ValidationException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListAccountsForAdminService implements ListAccountsForAdminUseCase {

    private final AccountDirectoryPort directory;

    @Override
    public PageResult<AccountSummary> users(ListAccountsQuery query) {
        return directory.findUsers(status(query.status()), city(query.city()), query.page());
    }

    @Override
    public PageResult<AccountSummary> promoters(ListAccountsQuery query) {
        return directory.findPromoters(status(query.status()), city(query.city()), query.page());
    }

    private static AccountStatus status(String raw) {
        if (raw == null || raw.isBlank()) return null;
        return Arrays.stream(AccountStatus.values())
                .filter(status -> status.name().equalsIgnoreCase(raw.strip()))
                .findFirst()
                .orElseThrow(() -> new ValidationException("INVALID_ACCOUNT_STATUS", "Unknown account status"));
    }

    private static String city(String raw) {
        return raw == null || raw.isBlank() ? null : raw.strip();
    }
}
