package com.gresk.modules.musicdna.application.usecase;

import com.gresk.modules.musicdna.application.port.in.CalculateUserMusicDnaUseCase;
import com.gresk.modules.musicdna.application.port.in.RecalculateActiveUsersMusicDnaUseCase;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaSignalsPort;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

/** Una persona que falla no detiene a las demás. */
@Slf4j
@Service
@RequiredArgsConstructor
public class RecalculateActiveUsersMusicDnaService implements RecalculateActiveUsersMusicDnaUseCase {

    private static final Duration ACTIVITY_WINDOW = Duration.ofDays(7);

    private final MusicDnaSignalsPort signals;
    private final CalculateUserMusicDnaUseCase calculate;

    @Override
    public void execute() {
        int recalculated = 0;
        for (UserId userId : signals.findUsersActiveSince(Instant.now().minus(ACTIVITY_WINDOW))) {
            try {
                calculate.execute(userId);
                recalculated++;
            } catch (RuntimeException e) {
                log.warn("No se ha podido recalcular el ADN musical del usuario {}", userId, e);
            }
        }
        log.info("Recalculados {} ADN musicales", recalculated);
    }
}
