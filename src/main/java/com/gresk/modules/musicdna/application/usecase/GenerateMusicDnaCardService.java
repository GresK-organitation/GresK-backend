package com.gresk.modules.musicdna.application.usecase;

import com.gresk.modules.musicdna.application.port.in.GenerateMusicDnaCardUseCase;
import com.gresk.modules.musicdna.domain.exception.MusicDnaNotShareableException;
import com.gresk.modules.musicdna.domain.model.MusicDnaCard;
import com.gresk.modules.musicdna.domain.model.UserMusicDna;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaCardRendererPort;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaCardRepository;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaRepository;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.port.out.ImageStoragePort;
import com.gresk.shared.domain.valueobject.AssetId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GenerateMusicDnaCardService implements GenerateMusicDnaCardUseCase {

    private static final String CARDS = "musicdna/cards";

    private final MusicDnaRepository musicDna;
    private final MusicDnaCardRepository cards;
    private final MusicDnaCardRendererPort renderer;
    private final ImageStoragePort images;

    @Override
    @Transactional
    public MusicDnaCard execute(UserId userId) {
        UserMusicDna dna = musicDna.findByUserId(userId).filter(UserMusicDna::isShareable).orElseThrow(MusicDnaNotShareableException::new);
        return cards.findLatestByUserId(userId).filter(card -> card.isCurrentFor(dna)).orElseGet(() -> issue(dna));
    }

    private MusicDnaCard issue(UserMusicDna dna) {
        AssetId image = images.uploadBytes(renderer.renderPng(dna), dna.userId().value().toString(), CARDS);
        MusicDnaCard card = MusicDnaCard.issue(image, dna);
        cards.save(card);
        return card;
    }
}
