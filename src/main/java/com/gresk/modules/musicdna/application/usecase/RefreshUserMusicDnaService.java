package com.gresk.modules.musicdna.application.usecase;

import com.gresk.modules.musicdna.application.port.in.CalculateUserMusicDnaUseCase;
import com.gresk.modules.musicdna.application.port.in.RefreshUserMusicDnaUseCase;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaRepository;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class RefreshUserMusicDnaService implements RefreshUserMusicDnaUseCase {

    private final MusicDnaRepository musicDna;
    private final CalculateUserMusicDnaUseCase calculate;

    @Override
    @Transactional
    public void execute(UserId userId) {
        boolean fresh = musicDna.findByUserId(userId).filter(dna -> !dna.isStale(Instant.now())).isPresent();
        if (!fresh) calculate.execute(userId);
    }
}
