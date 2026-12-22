package com.gresk.modules.account.application.usecase;

import com.gresk.modules.account.domain.port.out.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/** Borra los refresh tokens caducados: ya no valen, y tampoco hacen falta para detectar reutilización. */
@Service
@RequiredArgsConstructor
public class PurgeExpiredSessionsUseCase {

    private final RefreshTokenRepository refreshTokens;

    @Transactional
    public int execute(Instant now) {
        return refreshTokens.deleteExpiredBefore(now);
    }
}
