package com.gresk.modules.discovery.domain.model.collection;

import com.gresk.modules.discovery.domain.model.profile.SizeTier;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class UserArtistDiscoveryTest {

    private final UserArtistDiscovery discovery = UserArtistDiscovery.discover(UserId.of(UUID.randomUUID()), ArtistId.generate(),
            SizeTier.SMALL, DiscoverySource.SAVE);

    @Test
    void lasAccionesSeSumanYSeQuitanSinRepetirse() {
        discovery.addSource(DiscoverySource.SAVE);
        discovery.addSource(DiscoverySource.LISTEN);
        assertThat(discovery.getSources()).containsExactlyInAnyOrder(DiscoverySource.SAVE, DiscoverySource.LISTEN);
        discovery.removeSource(DiscoverySource.SAVE);
        assertThat(discovery.getSources()).containsExactly(DiscoverySource.LISTEN);
    }

    @Test
    void elSelloDiceSiHaCrecidoOSiLoVioEnDirectoDespues() {
        Instant before = discovery.getDiscoveredAt().minusSeconds(1);
        Instant after = discovery.getDiscoveredAt().plusSeconds(1);
        assertThat(discovery.stamp(SizeTier.SMALL, null)).isEqualTo(EarlyStamp.NONE);
        assertThat(discovery.stamp(SizeTier.MICRO, before)).isEqualTo(EarlyStamp.NONE);
        assertThat(discovery.stamp(SizeTier.EMERGING, before)).isEqualTo(EarlyStamp.GREW);
        assertThat(discovery.stamp(SizeTier.EMERGING, after)).isEqualTo(EarlyStamp.ATTENDED);
    }
}
