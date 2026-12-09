package com.gresk.modules.musicdna.application.usecase;

import com.gresk.modules.musicdna.domain.model.UserMusicDna;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaHistoryRepository;
import com.gresk.modules.user.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GetMyMusicDnaHistoryUseCase {

    private static final int MAX_LIMIT = 52;

    private final MusicDnaHistoryRepository historyRepository;

    public List<UserMusicDna> execute(UserId userId, int limit) {
        int boundedLimit = Math.min(Math.max(limit, 1), MAX_LIMIT);
        return historyRepository.findHistory(userId, boundedLimit);
    }
}
