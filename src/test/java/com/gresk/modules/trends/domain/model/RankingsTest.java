package com.gresk.modules.trends.domain.model;

import com.gresk.modules.trends.application.query.RankingQuery;
import com.gresk.modules.trends.application.query.TopRatedArtistsQuery;
import com.gresk.modules.trends.domain.exception.InvalidPeriodException;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RankingsTest {

    private static final Instant START = Instant.parse("2026-12-01T00:00:00Z");

    @Test
    void periodo_dosPeticionesSeguidasPreguntanPorLoMismo() {
        Period first = new Period(START.plusSeconds(1), START.plusSeconds(3_601));
        Period second = new Period(START.plusSeconds(299), START.plusSeconds(3_899));

        assertThat(first).isEqualTo(second).isEqualTo(new Period(START, START.plusSeconds(3_600)));
    }

    @Test
    void periodo_queAcabaAntesDeEmpezarODuraMuyPoco_falla() {
        assertThatThrownBy(() -> new Period(START, START.minusSeconds(3_600))).isInstanceOf(InvalidPeriodException.class);
        assertThatThrownBy(() -> new Period(START, START.plusSeconds(10))).isInstanceOf(InvalidPeriodException.class);
    }

    @Test
    void generos_primeroLosQueMasCrecenYAIgualdadLosQueMasTienen() {
        List<GenreTrend> ranking = GenreTrend.rank(
                List.of(new GenreCount("ROCK", 6), new GenreCount("INDIE", 1), new GenreCount("JAZZ", 4), new GenreCount("POP", 1)),
                List.of(new GenreCount("ROCK", 2), new GenreCount("JAZZ", 4), new GenreCount("FOLK", 3)), 10);

        assertThat(ranking).extracting(GenreTrend::genre).containsExactly("ROCK", "INDIE", "POP", "JAZZ", "FOLK");
        assertThat(ranking).extracting(GenreTrend::growthPercent).containsExactly(200.0, 100.0, 100.0, 0.0, -100.0);
        assertThat(GenreTrend.rank(List.of(new GenreCount("ROCK", 1), new GenreCount("POP", 1)), List.of(), 1)).hasSize(1);
        assertThat(new GenreTrend("ROCK", 0, 0).growthPercent()).isZero();
    }

    @Test
    void limites_seRecortanALoPermitido() {
        Period period = new Period(START, START.plusSeconds(3_600));

        assertThat(new RankingQuery(period, 5_000).limit()).isEqualTo(100);
        assertThat(new RankingQuery(period, -1).limit()).isEqualTo(1);
        assertThat(new TopRatedArtistsQuery(-5, 10).minReviews()).isEqualTo(1);
    }
}
