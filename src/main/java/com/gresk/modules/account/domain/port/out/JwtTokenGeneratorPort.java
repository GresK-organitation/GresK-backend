package com.gresk.modules.account.domain.port.out;

import com.gresk.modules.account.domain.model.AuthToken;
import com.gresk.shared.domain.id.AccountId;
import com.gresk.shared.domain.Role;

import java.util.Set;

public interface JwtTokenGeneratorPort {

    AuthToken generate(AccountId accountId, Set<Role> roles);
}
