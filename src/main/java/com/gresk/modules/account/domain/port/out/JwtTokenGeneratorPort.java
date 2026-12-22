package com.gresk.modules.account.domain.port.out;

import com.gresk.modules.account.domain.model.AuthToken;
import com.gresk.shared.domain.Role;
import com.gresk.shared.domain.id.AccountId;

import java.util.Set;

/** Emite el access token que identifica a la cuenta en cada petición. */
public interface JwtTokenGeneratorPort {

    AuthToken generate(AccountId accountId, Set<Role> roles);
}
