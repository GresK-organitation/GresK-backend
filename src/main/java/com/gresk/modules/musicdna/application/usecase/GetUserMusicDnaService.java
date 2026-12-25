package com.gresk.modules.musicdna.application.usecase;

import com.gresk.modules.musicdna.application.port.in.GetUserMusicDnaUseCase;
import com.gresk.modules.musicdna.domain.exception.MusicDnaNotFoundException;
import com.gresk.modules.musicdna.domain.model.UserMusicDna;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaRepository;
import com.gresk.modules.social.api.SocialApi;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetUserMusicDnaService implements GetUserMusicDnaUseCase {

    private final MusicDnaRepository musicDna;
    private final SocialApi social;

    /** El de una cuenta privada responde igual que si no lo tuviera calculado. */
    @Override
    public UserMusicDna execute(UserId userId, UserId viewerId) {
        if (!social.canSeeActivityOf(viewerId.value(), userId.value())) throw new MusicDnaNotFoundException(userId);
        return musicDna.findByUserId(userId).orElseThrow(() -> new MusicDnaNotFoundException(userId));
    }
}
