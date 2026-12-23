package com.gresk.modules.musicdna.domain.model;

import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.valueobject.AssetId;

import java.time.Instant;
import java.util.UUID;

/**
 * La imagen de un ADN musical en un momento dado, hecha para compartirse fuera de la app. No cambia nunca: si el ADN se
 * recalcula se hace otra y los enlaces antiguos siguen valiendo.
 *
 * @param shareToken            identifica la carta en su enlace público y no dice de quién es
 * @param sourceDnaCalculatedAt de cuándo es el ADN dibujado
 */
public record MusicDnaCard(MusicDnaCardId id, UserId userId, String shareToken, AssetId imageAssetId, String summaryPhrase,
                           Instant sourceDnaCalculatedAt, Instant createdAt) {

    public static MusicDnaCard issue(AssetId imageAssetId, UserMusicDna dna) {
        return new MusicDnaCard(MusicDnaCardId.generate(), dna.userId(), UUID.randomUUID().toString().replace("-", ""), imageAssetId,
                dna.summaryPhrase(), dna.calculatedAt(), Instant.now());
    }

    public boolean isCurrentFor(UserMusicDna dna) {
        return sourceDnaCalculatedAt.equals(dna.calculatedAt());
    }
}
