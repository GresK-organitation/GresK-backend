package com.gresk.modules.musicdna.application.usecase;

import com.gresk.modules.musicdna.application.port.in.GenerateMusicDnaCardUseCase;
import com.gresk.modules.musicdna.domain.exception.MusicDnaNotShareableException;
import com.gresk.modules.musicdna.domain.model.MusicDnaCard;
import com.gresk.modules.musicdna.domain.model.UserMusicDna;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaCardRendererPort;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaCardRepository;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaRepository;
import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.port.out.ImageStoragePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Dibujar y subir la imagen va fuera de cualquier transacción; si no se puede guardar la carta, la imagen se borra. */
@Service
@RequiredArgsConstructor
public class GenerateMusicDnaCardService implements GenerateMusicDnaCardUseCase {

    private static final String CARDS = "musicdna/cards";

    private final MusicDnaRepository musicDna;
    private final MusicDnaCardRepository cards;
    private final MusicDnaCardRendererPort renderer;
    private final ImageStoragePort images;

    @Override
    public MusicDnaCard execute(UserId userId) {
        UserMusicDna dna = musicDna.findByUserId(userId).filter(UserMusicDna::isShareable).orElseThrow(MusicDnaNotShareableException::new);
        return cards.findLatestByUserId(userId).filter(card -> card.isCurrentFor(dna)).orElseGet(() -> issue(dna));
    }

    private MusicDnaCard issue(UserMusicDna dna) {
        FileUpload png = new FileUpload("adn-musical.png", "image/png", renderer.renderPng(dna));
        return images.uploadThen(png, CARDS, image -> {
            MusicDnaCard card = MusicDnaCard.issue(image, dna);
            cards.save(card);
            return card;
        });
    }
}
