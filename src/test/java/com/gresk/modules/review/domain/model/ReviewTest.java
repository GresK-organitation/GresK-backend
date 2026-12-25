package com.gresk.modules.review.domain.model;

import com.gresk.modules.review.domain.exception.InvalidRatingException;
import com.gresk.shared.domain.exception.ValidationException;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.TicketId;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.valueobject.ImageUrl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReviewTest {

    private static final DetailedRating RATING = DetailedRating.of(5, 4, 4, 5, 4);

    private static Review review(String comment, String photo) {
        return Review.create(UserId.of(UUID.randomUUID()), EventId.generate(), TicketId.generate(), AttendanceVerification.TICKET_VERIFIED,
                new ReviewContent(RATING, new ReviewComment(comment), ImageUrl.of(photo), null));
    }

    @ParameterizedTest(name = "comentario {0}, foto {1}: {2} puntos")
    @CsvSource({", , 50", "Genial, , 75", "'  ', , 50", ", https://fotos.test/1.jpg, 70", "Genial, https://fotos.test/1.jpg, 95"})
    void losPuntosDependenDeLoQueSeRellena(String comment, String photo, int points) {
        assertThat(review(comment, photo).getPointsAwarded()).isEqualTo(points);
    }

    @Test
    void corregirla_cambiaElContenidoPeroNoLosPuntos() {
        Review review = review(null, null);
        review.update(new ReviewContent(DetailedRating.of(1, 1, 1, 1, 2), new ReviewComment(" Mal "), null, null));

        assertThat(review.getContent().rating().overall().value()).isEqualTo(1);
        assertThat(review.getContent().comment().value()).isEqualTo("Mal");
        assertThat(review.getPointsAwarded()).isEqualTo(50);
        assertThat(review.isPublished()).isTrue();
        review.hide();
        assertThat(review.isPublished()).isFalse();
    }

    @Test
    void lasNotasVanDeUnoACincoYLaGlobalEsSuMedia() {
        assertThat(RATING.overall().value()).isEqualTo(4);
        assertThat(DetailedRating.of(5, 5, 5, 4, 4).overall().value()).isEqualTo(5);
        assertThatThrownBy(() -> new Rating(0)).isInstanceOf(InvalidRatingException.class);
        assertThatThrownBy(() -> new Rating(6)).isInstanceOf(InvalidRatingException.class);
    }

    @Test
    void elComentarioAdmiteHasta300Caracteres() {
        assertThat(new ReviewComment("a".repeat(300)).value()).hasSize(300);
        assertThatThrownBy(() -> new ReviewComment("a".repeat(301))).isInstanceOf(ValidationException.class);
    }

    @Test
    void losAtributosSeNormalizanYTienenLimites() {
        assertThat(ReviewCustomAttributes.of(Map.of(" Dresscode ", " formal ")).asMap()).containsExactly(Map.entry("dresscode", "formal"));
        assertThat(ReviewCustomAttributes.of(null).isEmpty()).isTrue();
        assertThat(ReviewCustomAttributes.reconstitute(Map.of("a", "b")).asMap()).hasSize(1);
        List<Map<String, String>> invalid = List.of(Map.of("a", " "), Map.of("a".repeat(31), "b"), Map.of("a", "b".repeat(101)),
                Map.of("a", "1", "A", "2"), Map.of("a", "1", "b", "1", "c", "1", "d", "1", "e", "1", "f", "1"));
        assertThat(invalid).allSatisfy(attributes ->
                assertThatThrownBy(() -> ReviewCustomAttributes.of(attributes)).isInstanceOf(InvalidRatingException.class));
    }
}
