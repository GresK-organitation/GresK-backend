package com.gresk.modules.musicdna.application.usecase;

import com.gresk.modules.musicdna.application.port.in.GetMyMusicDnaUseCase;
import com.gresk.modules.musicdna.domain.model.UserMusicDna;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaRefreshPort;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaRepository;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GetMyMusicDnaService implements GetMyMusicDnaUseCase {

    private final MusicDnaRepository musicDna;
    private final MusicDnaRefreshPort refresh;

    @Override
    public Optional<UserMusicDna> execute(UserId userId) {
        Optional<UserMusicDna> current = musicDna.findByUserId(userId);
        if (current.filter(dna -> dna.isStale(Instant.now())).isPresent()) refresh.refreshLater(userId);
        return current;
    }
}
