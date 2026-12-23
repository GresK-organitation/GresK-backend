package com.gresk.modules.musicdna.infrastructure.adapter.async;

import com.gresk.modules.musicdna.application.port.in.RefreshUserMusicDnaUseCase;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaRefreshPort;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AsyncMusicDnaRefreshAdapter implements MusicDnaRefreshPort {

    private final RefreshUserMusicDnaUseCase refresh;

    @Async
    @Override
    public void refreshLater(UserId userId) {
        refresh.execute(userId);
    }
}
