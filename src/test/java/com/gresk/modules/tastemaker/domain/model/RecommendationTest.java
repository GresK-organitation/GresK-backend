package com.gresk.modules.tastemaker.domain.model;

import com.gresk.modules.tastemaker.domain.exception.InvalidRecommendationException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RecommendationTest {

    private static final UUID EVENT = UUID.randomUUID();

    private final Recommendation recommendation = draft(" Id ", SponsorshipInfo.ORGANIC);

    @Test
    void naceEnBorradorYSePublicaConElConflictoCalculado() {
        assertThat(recommendation.getStatus()).isEqualTo(RecommendationStatus.DRAFT);
        assertThat(recommendation.getNote()).isEqualTo("Id");
        assertThat(recommendation.isPublishedFor(RecommendationTargetType.EVENT, EVENT)).isFalse();

        recommendation.publish(true);

        assertThat(recommendation.isConflictOfInterest()).isTrue();
        assertThat(recommendation.getPublishedAt()).isNotNull();
        assertThat(recommendation.isPublishedFor(RecommendationTargetType.EVENT, EVENT)).isTrue();
        assertThat(recommendation.isPublishedFor(RecommendationTargetType.ARTIST, EVENT)).isFalse();
        assertThat(recommendation.isPublishedFor(RecommendationTargetType.EVENT, UUID.randomUUID())).isFalse();
    }

    @Test
    void sePublicaYSeRetiraUnaSolaVez() {
        assertThatThrownBy(recommendation::retract).isInstanceOf(InvalidRecommendationException.class);
        recommendation.publish(false);
        assertThatThrownBy(() -> recommendation.publish(false)).isInstanceOf(InvalidRecommendationException.class);
        recommendation.retract();
        assertThat(recommendation.getRetractedAt()).isNotNull();
        assertThatThrownBy(recommendation::retract).isInstanceOf(InvalidRecommendationException.class);
        assertThatThrownBy(() -> recommendation.publish(false)).isInstanceOf(InvalidRecommendationException.class);
    }

    @Test
    void laNotaEsOpcionalYTieneTope() {
        assertThat(draft(" ", SponsorshipInfo.ORGANIC).getNote()).isNull();
        assertThatThrownBy(() -> draft("a".repeat(1001), SponsorshipInfo.ORGANIC)).isInstanceOf(InvalidRecommendationException.class);
    }

    @Test
    void siEstaPatrocinadaTieneQueDecirPorQuien() {
        assertThat(new SponsorshipInfo(true, "Cervezas Alba").sponsorName()).isEqualTo("Cervezas Alba");
        assertThat(new SponsorshipInfo(false, " ")).isEqualTo(SponsorshipInfo.ORGANIC);
        assertThatThrownBy(() -> new SponsorshipInfo(true, " ")).isInstanceOf(InvalidRecommendationException.class);
        assertThatThrownBy(() -> new SponsorshipInfo(true, "a".repeat(151))).isInstanceOf(InvalidRecommendationException.class);
        assertThatThrownBy(() -> new SponsorshipInfo(false, "Cervezas Alba")).isInstanceOf(InvalidRecommendationException.class);
    }

    private static Recommendation draft(String note, SponsorshipInfo sponsorship) {
        return Recommendation.draft(TastemakerId.generate(), RecommendationTargetType.EVENT, EVENT, note, sponsorship);
    }
}
