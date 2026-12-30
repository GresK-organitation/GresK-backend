package com.gresk.modules.booking.domain.model.valueobject;

import com.gresk.modules.booking.domain.exception.InvalidBookingDataException;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BookingValueObjectsTest {

    @Test
    @DisplayName("Sin radio manda la ciudad; con radio, la región")
    void overlaps_porCiudadORegion() {
        Territory girona = new Territory("España", "Cataluña", "Girona", null);
        assertThat(girona.overlaps(new Territory("ESPAÑA", null, "girona", null))).isTrue();
        assertThat(girona.overlaps(new Territory("Francia", null, "Girona", null))).isFalse();
        assertThat(girona.overlaps(new Territory("España", "Cataluña", "Reus", null))).isFalse();
        assertThat(girona.overlaps(new Territory("España", "cataluña", "Reus", 50.0))).isTrue();
        assertThat(girona.overlaps(new Territory("España", null, "Reus", 50.0))).isFalse();
        assertThat(new Territory("España", null, "Girona", 50.0).overlaps(new Territory("España", null, "Reus", null))).isFalse();
    }

    @Test
    void daySheet_ordenaPorHora() {
        DaySheet sheet = new DaySheet(LocalDate.EPOCH, List.of(new DaySheetEntry(LocalTime.of(20, 0), DaySheetItemType.DOORS, "Puertas", null),
                new DaySheetEntry(LocalTime.of(10, 0), DaySheetItemType.LOAD_IN, "Carga", null)));
        assertThat(sheet.entries()).extracting(DaySheetEntry::label).containsExactly("Carga", "Puertas");
    }

    @Test
    void dateRange_noAdmiteTramosAlRevesNiEternos() {
        Instant now = Instant.now();
        assertThat(new DateRange(now, now).from()).isEqualTo(now);
        assertInvalid(() -> new DateRange(now, now.minusSeconds(1)));
        assertInvalid(() -> new DateRange(now, now.plus(1501, ChronoUnit.DAYS)));
        assertInvalid(() -> new DateRange(null, now));
    }

    @Test
    void datosQueFaltan_seRechazan() {
        Territory place = new Territory("España", null, "Girona", null);
        assertInvalid(() -> new Territory(" ", null, "Girona", null));
        assertInvalid(() -> new Territory("España", null, null, null));
        assertInvalid(() -> new Territory("España", null, "Girona", 0.0));
        assertInvalid(() -> new VenueRef(null, "", place));
        assertInvalid(() -> new VenueRef(null, "Sala", null));
        assertInvalid(() -> new TerritorialExclusivity(null, 1, 1));
        assertInvalid(() -> new TerritorialExclusivity(place, -1, 1));
        assertInvalid(() -> new MilestoneBlueprint(null, "Pago", 0));
        assertInvalid(() -> new MilestoneBlueprint(MilestoneType.PAYMENT, " ", 0));
        assertInvalid(() -> new DaySheet(null, null));
        assertInvalid(() -> new DaySheetEntry(null, DaySheetItemType.DOORS, "Puertas", null));
        assertInvalid(() -> new DaySheetEntry(LocalTime.NOON, null, "Puertas", null));
        assertInvalid(() -> new DaySheetEntry(LocalTime.NOON, DaySheetItemType.DOORS, " ", null));
    }

    private static void assertInvalid(ThrowingCallable creation) {
        assertThatThrownBy(creation).isInstanceOf(InvalidBookingDataException.class);
    }
}
