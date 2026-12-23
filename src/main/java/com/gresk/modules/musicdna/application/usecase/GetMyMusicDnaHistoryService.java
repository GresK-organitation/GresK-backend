package com.gresk.modules.musicdna.application.usecase;

import com.gresk.modules.musicdna.application.port.in.GetMyMusicDnaHistoryUseCase;
import com.gresk.modules.musicdna.domain.model.UserMusicDna;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaRepository;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GetMyMusicDnaHistoryService implements GetMyMusicDnaHistoryUseCase {

    /** Un año, a un cálculo por semana. */
    private static final int MAX = 52;

    private final MusicDnaRepository musicDna;

    @Override
    public List<UserMusicDna> execute(UserId userId, int limit) {
        return musicDna.findHistory(userId, Math.clamp(limit, 1, MAX));
    }
}
