package com.gresk.modules.musicdna.application.usecase;

import com.gresk.modules.musicdna.application.port.in.RecordMusicDnaCardShareUseCase;
import com.gresk.modules.musicdna.domain.exception.MusicDnaCardNotFoundException;
import com.gresk.modules.musicdna.domain.model.MusicDnaCard;
import com.gresk.modules.musicdna.domain.model.ShareChannel;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaCardRepository;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaCardShareRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;

/** Lo llama cualquiera sin sesión, así que se cuenta una vez por carta, canal y día: insistir no sube la cifra. */
@Service
@RequiredArgsConstructor
public class RecordMusicDnaCardShareService implements RecordMusicDnaCardShareUseCase {

    private static final ZoneId MADRID = ZoneId.of("Europe/Madrid");

    private final MusicDnaCardRepository cards;
    private final MusicDnaCardShareRepository shares;

    @Override
    public void execute(String shareToken, ShareChannel channel) {
        MusicDnaCard card = cards.findByShareToken(shareToken).orElseThrow(MusicDnaCardNotFoundException::new);
        shares.record(card.id(), channel, LocalDate.now(MADRID));
    }
}
