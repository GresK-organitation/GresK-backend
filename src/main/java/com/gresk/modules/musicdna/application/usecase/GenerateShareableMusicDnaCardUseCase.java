package com.gresk.modules.musicdna.application.usecase;

import com.gresk.modules.musicdna.domain.exception.MusicDnaNotShareableException;
import com.gresk.modules.musicdna.domain.model.DnaDataSufficiency;
import com.gresk.modules.musicdna.domain.model.MusicDnaCard;
import com.gresk.modules.musicdna.domain.model.UserMusicDna;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaCardImageRenderer;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaCardRepository;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaRepository;
import com.gresk.modules.user.domain.model.UserId;
import com.gresk.shared.domain.port.out.ImageStoragePort;
import com.gresk.shared.domain.valueobject.AssetId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Genera (o reutiliza, si ya existe una vigente) la carta exportable del
 * ADN Musical de un usuario. Idempotente respecto al snapshot: si la
 * última carta ya corresponde al ADN actual, no vuelve a renderizar ni
 * subir la imagen.
 */
@Service
@RequiredArgsConstructor
public class GenerateShareableMusicDnaCardUseCase {

    private static final String CARD_FOLDER = "musicdna/cards";

    private final MusicDnaRepository       musicDnaRepository;
    private final MusicDnaCardRepository   cardRepository;
    private final MusicDnaCardImageRenderer renderer;
    private final ImageStoragePort         imageStoragePort;

    @Transactional
    public MusicDnaCard execute(UserId userId) {
        UserMusicDna dna = musicDnaRepository.findByUserId(userId)
                .orElseThrow(() -> new MusicDnaNotShareableException(
                        "No hay ADN Musical calculado todavía para el usuario: " + userId));

        if (dna.getDataSufficiency() == DnaDataSufficiency.INSUFFICIENT) {
            throw new MusicDnaNotShareableException(
                    "El ADN Musical no tiene datos suficientes para compartirse: " + userId);
        }

        return cardRepository.findLatestByUserId(userId)
                .filter(existing -> existing.isCurrentFor(dna))
                .orElseGet(() -> issueNewCard(userId, dna));
    }

    private MusicDnaCard issueNewCard(UserId userId, UserMusicDna dna) {
        byte[] png = renderer.renderPng(dna);
        AssetId imageAssetId = imageStoragePort.uploadBytes(png, userId.value().toString(), CARD_FOLDER);
        MusicDnaCard card = MusicDnaCard.issue(userId, imageAssetId, dna);
        return cardRepository.save(card);
    }
}
