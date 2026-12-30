package com.gresk.modules.account.application.usecase;

import com.gresk.modules.account.application.port.in.PurgeExpiredSessionsUseCase;
import com.gresk.modules.account.domain.port.out.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class PurgeExpiredSessionsService implements PurgeExpiredSessionsUseCase {

    private final RefreshTokenRepository refreshTokens;

    @Override
    @Transactional
    public int execute(Instant now) {
        return refreshTokens.deleteExpiredBefore(now);
    }
}
