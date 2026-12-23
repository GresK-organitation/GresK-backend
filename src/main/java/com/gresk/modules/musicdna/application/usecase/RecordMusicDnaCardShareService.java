package com.gresk.modules.musicdna.application.usecase;

import com.gresk.modules.musicdna.application.port.in.RecordMusicDnaCardShareUseCase;
import com.gresk.modules.musicdna.domain.exception.MusicDnaCardNotFoundException;
import com.gresk.modules.musicdna.domain.model.MusicDnaCard;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaCardRepository;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaCardShareRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RecordMusicDnaCardShareService implements RecordMusicDnaCardShareUseCase {

    private final MusicDnaCardRepository cards;
    private final MusicDnaCardShareRepository shares;

    @Override
    public void execute(String shareToken, String channel) {
        MusicDnaCard card = cards.findByShareToken(shareToken).orElseThrow(MusicDnaCardNotFoundException::new);
        shares.record(card.id(), channel);
    }
}
