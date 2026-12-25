package com.gresk.modules.account.application.usecase;

import com.gresk.modules.account.application.dto.Session;
import com.gresk.modules.account.domain.model.Account;
import com.gresk.modules.account.domain.model.RefreshToken;
import com.gresk.modules.account.domain.port.out.JwtTokenGeneratorPort;
import com.gresk.modules.account.domain.port.out.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

/** Abre y renueva sesiones. No comprueba quién la pide: eso es de los casos de uso. */
@Service
public class SessionIssuer {

    private final JwtTokenGeneratorPort accessTokens;
    private final RefreshTokenRepository refreshTokens;
    private final Duration refreshTtl;

    public SessionIssuer(JwtTokenGeneratorPort accessTokens, RefreshTokenRepository refreshTokens,
                         @Value("${gresk.security.refresh-token.ttl:30d}") Duration refreshTtl) {
        this.accessTokens = accessTokens;
        this.refreshTokens = refreshTokens;
        this.refreshTtl = refreshTtl;
    }

    @Transactional
    public Session open(Account account, String userAgent) {
        return issue(account, RefreshToken.open(account.getId(), userAgent, Instant.now(), refreshTtl));
    }

    @Transactional
    public Session rotate(Account account, RefreshToken current, String userAgent) {
        Instant now = Instant.now();
        refreshTokens.save(current.usedAt(now));
        return issue(account, current.rotate(userAgent, now, refreshTtl));
    }

    private Session issue(Account account, RefreshToken.Issued issued) {
        refreshTokens.save(issued.token());
        return new Session(accessTokens.generate(account.getId(), account.getRoles()), issued.rawValue());
    }
}
