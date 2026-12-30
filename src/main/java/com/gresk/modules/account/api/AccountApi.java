package com.gresk.modules.account.api;

import com.gresk.shared.domain.AccountStatus;

import java.util.UUID;

/** Lo que otros módulos pueden saber de una cuenta. */
public interface AccountApi {

    /** @throws com.gresk.shared.domain.exception.NotFoundException {@code ACCOUNT_NOT_FOUND} si no existe */
    AccountStatus statusOf(UUID accountId);
}
