package com.gresk.modules.musicdna.application.usecase;

import com.gresk.modules.musicdna.domain.exception.MusicDnaNotFoundException;
import com.gresk.modules.musicdna.domain.model.MusicDnaCard;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaCardRepository;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaCardShareEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Analítica de growth: registra que una carta se compartió por un canal. */
@Service
@RequiredArgsConstructor
public class RecordMusicDnaCardSharedUseCase {

    private final MusicDnaCardRepository            cardRepository;
    private final MusicDnaCardShareEventRepository  shareEventRepository;

    public void execute(String shareToken, String channel) {
        MusicDnaCard card = cardRepository.findByShareToken(shareToken)
                .orElseThrow(() -> new MusicDnaNotFoundException("Card not found for token: " + shareToken));
        shareEventRepository.record(card.id(), channel);
    }
}
