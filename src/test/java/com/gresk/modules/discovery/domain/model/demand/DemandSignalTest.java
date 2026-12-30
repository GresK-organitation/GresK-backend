package com.gresk.modules.discovery.domain.model.demand;

import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.valueobject.CitySlug;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class DemandSignalTest {

    private static final DemandCity GIRONA = DemandCity.uncatalogued("Girona", new CitySlug("girona"));
    private static final DemandCity MADRID = DemandCity.uncatalogued("Madrid", new CitySlug("madrid"));

    private final DemandSignal signal = DemandSignal.raise(ArtistId.generate(), UserId.of(UUID.randomUUID()), GIRONA, DemandSource.ARTIST_PROFILE);

    @Test
    void unVotoNuevoEstaActivo() {
        assertThat(signal.isActive()).isTrue();
        assertThat(signal.getReactivationCount()).isZero();
        assertThat(signal.getFirstRaisedAt()).isEqualTo(signal.getCreatedAt()).isEqualTo(signal.getRaisedAt());
    }

    @Test
    void retirarloDosVeces_soloCuentaLaPrimera() {
        assertThat(signal.withdraw()).isTrue();
        assertThat(signal.getWithdrawnAt()).isNotNull();
        assertThat(signal.withdraw()).isFalse();
        assertThat(signal.getStatus()).isEqualTo(DemandSignalStatus.WITHDRAWN);
    }

    @Test
    void volverADarlo_usaLaCiudadActualYConservaLaPrimeraFecha() {
        Instant first = signal.getFirstRaisedAt();
        signal.withdraw();

        assertThat(signal.raiseAgain(MADRID, DemandSource.HEATMAP)).isTrue();

        assertThat(signal.isActive()).isTrue();
        assertThat(signal.getCity()).isEqualTo(MADRID);
        assertThat(signal.getSource()).isEqualTo(DemandSource.HEATMAP);
        assertThat(signal.getReactivationCount()).isEqualTo(1);
        assertThat(signal.getWithdrawnAt()).isNull();
        assertThat(signal.getFirstRaisedAt()).isEqualTo(first);
        assertThat(signal.getRaisedAt()).isAfterOrEqualTo(first);
    }

    @Test
    void siSigueActivo_volverADarloNoCambiaNada() {
        assertThat(signal.raiseAgain(MADRID, DemandSource.HEATMAP)).isFalse();
        assertThat(signal.getCity()).isEqualTo(GIRONA);
        assertThat(signal.getReactivationCount()).isZero();
    }
}
