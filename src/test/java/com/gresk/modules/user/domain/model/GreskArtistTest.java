package com.gresk.modules.user.domain.model;

import com.gresk.shared.domain.recommendation.RecommendationLabel;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class GreskArtistTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 22);

    @ParameterizedTest(name = "toca={0}, disco hace {1} días, popularidad {3} -> {2}: {4}")
    @CsvSource({
            "true,  1,  60, 40, PLAYING_THIS_WEEK",
            "false, 7,  60, 40, NEW_RELEASE",
            "false, 8,  45, 40, TRENDING_THIS_WEEK",
            "false, 8,  44, 40, NUEVO_ARTISTA",
            "false,  ,  60,   , NUEVO_ARTISTA",
            "false,  ,    ,   , NUEVO_ARTISTA",
    })
    void eligeElMotivoMasFuerte(boolean playing, Integer daysSinceRelease, Integer popularity, Integer previous, RecommendationLabel label) {
        LocalDate release = daysSinceRelease == null ? null : TODAY.minusDays(daysSinceRelease);

        assertThat(new GreskArtist("sp", "Grupo", playing, release, popularity, previous).label(TODAY)).isEqualTo(label);
    }
}
