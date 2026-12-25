package com.gresk.modules.email.domain.model;

import com.gresk.modules.email.domain.model.valueobject.RiderDiff;
import com.gresk.shared.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EmailRiderVersionTest {

    private static final UUID EVENT = UUID.randomUUID();

    @Test
    void loQueSacaLaIaEsUnaPropuestaHastaQueLaPromotoraLoConfirma() {
        EmailRiderVersion proposed = EmailRiderVersion.proposedByAi(EVENT, null, Map.of("monitores", 4), EmailMessageId.generate());

        assertThat(proposed.isConfirmed()).isFalse();
        assertThat(proposed.getDiffFromPrevious()).isNull();
        proposed.confirm();
        Instant confirmedAt = proposed.getConfirmedAt();
        proposed.confirm();
        assertThat(proposed.getConfirmedAt()).isEqualTo(confirmedAt);
    }

    @Test
    void cadaVersionDiceQueCambiaRespectoALaAnterior() {
        EmailRiderVersion first = EmailRiderVersion.writtenByPromoter(EVENT, null, Map.of("pa", "10kW", "monitores", 4), null);
        EmailRiderVersion second = EmailRiderVersion.writtenByPromoter(EVENT, first, Map.of("pa", "15kW", "cajas", 2), "Nuevo");

        assertThat(first.isConfirmed()).isTrue();
        assertThat(second.getVersionNumber()).isEqualTo(2);
        assertThat(second.getDiffFromPrevious()).isEqualTo(new RiderDiff(List.of("cajas: 2"), List.of("monitores: 4"),
                List.of(new RiderDiff.FieldChange("pa", "10kW", "15kW"))));
    }

    @Test
    void noSeGuardaUnoVacio() {
        assertThatThrownBy(() -> EmailRiderVersion.writtenByPromoter(EVENT, null, Map.of(), null)).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> EmailRiderVersion.writtenByPromoter(EVENT, null, null, null)).isInstanceOf(ValidationException.class);
    }
}
