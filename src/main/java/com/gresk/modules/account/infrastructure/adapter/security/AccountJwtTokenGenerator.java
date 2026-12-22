package com.gresk.modules.account.infrastructure.adapter.security;

import com.gresk.modules.account.domain.model.AuthToken;
import com.gresk.modules.account.domain.port.out.JwtTokenGeneratorPort;
import com.gresk.shared.domain.Role;
import com.gresk.shared.domain.id.AccountId;
import com.gresk.shared.infrastructure.security.JwtProperties;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Firma los access tokens. No llevan el email ni otros datos personales: un JWT lo lee cualquiera. */
@Component
@RequiredArgsConstructor
public class AccountJwtTokenGenerator implements JwtTokenGeneratorPort {

    private final JwtProperties properties;

    @Override
    public AuthToken generate(AccountId accountId, Set<Role> roles) {
        Instant now = Instant.now();
        List<String> roleNames = roles.stream().map(r -> "ROLE_" + r.name()).toList();

        String token = Jwts.builder()
                .id(UUID.randomUUID().toString())
                .issuer(properties.issuer())
                .audience().add(properties.audience()).and()
                .subject(accountId.value().toString())
                .claim("roles", roleNames)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(properties.accessTokenTtl())))
                .signWith(properties.signingKey())
                .compact();

        return new AuthToken(token, properties.accessTokenTtl().toMillis());
    }
}
