package com.gresk.shared.domain.id;

import com.gresk.shared.domain.exception.InvalidIdException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Los identificadores que cruzan módulos: dos con el mismo valor son iguales y no admiten un texto que no sea un UUID. */
class SharedIdsTest {

    static Stream<Arguments> parsers() {
        return Stream.of(
                parser(ArtistId::of, ArtistId::new), parser(ContractId::of, ContractId::new), parser(EventId::of, EventId::new),
                parser(JournalEntryId::of, JournalEntryId::new), parser(PromoterId::of, PromoterId::new), parser(ReviewId::of, ReviewId::new),
                parser(RiderId::of, RiderId::new), parser(SupplierId::of, SupplierId::new), parser(VenueId::of, VenueId::new));
    }

    private static Arguments parser(Function<String, Object> parse, Function<UUID, Object> create) {
        return Arguments.of(parse, create);
    }

    @ParameterizedTest
    @MethodSource("parsers")
    void seLeenDeUnTexto(Function<String, Object> parse, Function<UUID, Object> create) {
        UUID value = UUID.randomUUID();
        assertThat(parse.apply(value.toString())).isEqualTo(create.apply(value)).hasSameHashCodeAs(create.apply(value));
        assertThatThrownBy(() -> parse.apply("no-es-un-uuid")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void userId_noValido_esUnErrorDeValidacion() {
        assertThatThrownBy(() -> UserId.of(null)).isInstanceOf(InvalidIdException.class);
    }

    @Test
    void cadaIdNuevoEsDistinto() {
        assertThat(ArtistId.generate()).isNotEqualTo(ArtistId.generate());
        assertThat(ReviewId.generate()).isNotEqualTo(ReviewId.generate());
        assertThat(TicketId.generate()).isNotEqualTo(TicketId.generate());
        assertThat(JournalEntryId.generate()).isNotEqualTo(JournalEntryId.generate());
    }
}
