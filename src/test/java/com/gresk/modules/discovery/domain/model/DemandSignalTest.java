package com.gresk.modules.discovery.domain.model;

import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.discovery.domain.model.valueobject.DemandCity;
import com.gresk.modules.discovery.domain.model.valueobject.DemandSource;
import com.gresk.modules.user.domain.model.UserId;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DemandSignalTest {

    private final ArtistId artistId = ArtistId.generate();
    private final UserId userId = UserId.of(UUID.randomUUID());
    private final DemandCity barcelona = DemandCity.fromRaw("Barcelona");
    private final DemandCity madrid = DemandCity.fromRaw("Madrid");

    @Test
    void create_quedaActivaConFirstRaisedAtIgualACreatedAt() {
        DemandSignal signal = DemandSignal.create(artistId, userId, barcelona, DemandSource.ARTIST_PROFILE);

        assertTrue(signal.isActive());
        assertEquals(0, signal.getReactivationCount());
        assertEquals(signal.getCreatedAt(), signal.getFirstRaisedAt());
    }

    @Test
    void withdraw_marcaInactivaYRegistraWithdrawnAt() {
        DemandSignal signal = DemandSignal.create(artistId, userId, barcelona, DemandSource.ARTIST_PROFILE);

        signal.withdraw();

        assertFalse(signal.isActive());
        assertEquals(com.gresk.modules.discovery.domain.model.valueobject.DemandSignalStatus.WITHDRAWN, signal.getStatus());
    }

    @Test
    void withdraw_dosVecesLanzaExcepcion() {
        DemandSignal signal = DemandSignal.create(artistId, userId, barcelona, DemandSource.ARTIST_PROFILE);
        signal.withdraw();

        assertThrows(IllegalStateException.class, signal::withdraw);
    }

    @Test
    void reactivate_mientrasActivaLanzaExcepcion() {
        DemandSignal signal = DemandSignal.create(artistId, userId, barcelona, DemandSource.ARTIST_PROFILE);

        assertThrows(IllegalStateException.class,
                () -> signal.reactivate(madrid, DemandSource.ARTIST_PROFILE));
    }

    @Test
    void reactivate_incrementaContadorPeroNuncaMueveFirstRaisedAt() {
        DemandSignal signal = DemandSignal.create(artistId, userId, barcelona, DemandSource.ARTIST_PROFILE);
        var originalFirstRaisedAt = signal.getFirstRaisedAt();

        signal.withdraw();
        signal.reactivate(madrid, DemandSource.DISCOVERY_LIST);

        assertTrue(signal.isActive());
        assertEquals(1, signal.getReactivationCount());
        assertEquals(originalFirstRaisedAt, signal.getFirstRaisedAt());
        assertEquals(madrid, signal.getCity());
        assertEquals(DemandSource.DISCOVERY_LIST, signal.getSource());

        signal.withdraw();
        signal.reactivate(barcelona, DemandSource.ARTIST_PROFILE);

        assertEquals(2, signal.getReactivationCount());
        assertEquals(originalFirstRaisedAt, signal.getFirstRaisedAt());
    }
}
