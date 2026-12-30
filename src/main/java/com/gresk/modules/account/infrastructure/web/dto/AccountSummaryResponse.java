package com.gresk.modules.account.infrastructure.web.dto;

import com.gresk.modules.account.domain.model.AccountSummary;
import com.gresk.shared.domain.AccountStatus;

import java.time.Instant;
import java.util.UUID;

public record AccountSummaryResponse(UUID id, String name, String email, String city, AccountStatus status, Instant createdAt) {

    public static AccountSummaryResponse from(AccountSummary account) {
        return new AccountSummaryResponse(account.id(), account.name(), account.email(), account.city(), account.status(), account.createdAt());
    }
}
