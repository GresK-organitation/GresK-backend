package com.gresk.modules.musicdna.application.usecase;

import com.gresk.modules.musicdna.application.port.in.CalculateUserMusicDnaUseCase;
import com.gresk.modules.musicdna.domain.model.UserMusicDna;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaRepository;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaSignalsPort;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.port.out.UserTurnPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CalculateUserMusicDnaService implements CalculateUserMusicDnaUseCase {

    private final UserTurnPort turn;
    private final MusicDnaSignalsPort signals;
    private final MusicDnaRepository musicDna;

    @Override
    @Transactional
    public void execute(UserId userId) {
        turn.take("musicdna", userId);
        musicDna.save(UserMusicDna.calculate(userId, signals.findSignals(userId)));
    }
}
