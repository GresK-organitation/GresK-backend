package com.gresk.modules.musicdna.application.usecase;

import com.gresk.modules.musicdna.application.port.in.GetSharedMusicDnaCardUseCase;
import com.gresk.modules.musicdna.domain.exception.MusicDnaCardNotFoundException;
import com.gresk.modules.musicdna.domain.model.MusicDnaCard;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaCardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetSharedMusicDnaCardService implements GetSharedMusicDnaCardUseCase {

    private final MusicDnaCardRepository cards;

    @Override
    public MusicDnaCard execute(String shareToken) {
        return cards.findByShareToken(shareToken).orElseThrow(MusicDnaCardNotFoundException::new);
    }
}
