package com.gresk.modules.musicdna.domain.model;

import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.valueobject.AssetId;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class MusicDnaCardTest {

    private final UserMusicDna dna = MusicDnaFixtures.dna(UserId.of(UUID.randomUUID()), 4);
    private final MusicDnaCard card = MusicDnaCard.issue(AssetId.of("musicdna/cards/abc"), dna);

    @Test
    void elEnlaceNoDiceDeQuienEs() {
        assertThat(card.shareToken()).hasSize(32).isNotEqualTo(dna.userId().value().toString().replace("-", ""));
        assertThat(card.summaryPhrase()).isEqualTo(dna.summaryPhrase());
        assertThat(MusicDnaCard.issue(card.imageAssetId(), dna).shareToken()).isNotEqualTo(card.shareToken());
    }

    @Test
    void siElAdnSeRecalcula_laCartaYaNoEsLaActual() {
        assertThat(card.isCurrentFor(dna)).isTrue();
        assertThat(card.isCurrentFor(MusicDnaFixtures.calculatedAt(dna, Instant.now().plusSeconds(60)))).isFalse();
    }
}
