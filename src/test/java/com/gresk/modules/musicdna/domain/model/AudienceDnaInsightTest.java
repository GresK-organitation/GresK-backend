package com.gresk.modules.musicdna.domain.model;

import com.gresk.shared.domain.id.UserId;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class AudienceDnaInsightTest {

    private static UserMusicDna reviewer(int reviews) {
        return MusicDnaFixtures.dna(UserId.of(UUID.randomUUID()), reviews);
    }

    @Test
    void haceLaMediaDeCadaDimension() {
        UserMusicDna documented = reviewer(3);
        UserMusicDna empty = reviewer(0);
        AudienceDnaInsight insight = AudienceDnaInsight.of(List.of(documented, empty), 2);
        assertThat(insight.isSufficient()).isTrue();
        assertThat(insight.sampleSize()).isEqualTo(2);
        assertThat(insight.averageScores()).containsOnlyKeys(MusicDnaDimension.values());
        assertThat(insight.averageScores().get(MusicDnaDimension.AUTENTICIDAD)).isEqualByComparingTo("5");
    }

    @Test
    void conPocaGenteNoDaNingunaMedia() {
        assertThat(AudienceDnaInsight.of(List.of(reviewer(3)), 2)).isEqualTo(new AudienceDnaInsight(1, Map.of()));
        assertThat(AudienceDnaInsight.of(List.of(), 0).isSufficient()).isFalse();
    }
}
