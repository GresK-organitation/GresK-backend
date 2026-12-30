package com.gresk.modules.passport.domain.model;

import com.gresk.modules.passport.domain.exception.StampAlreadyRevokedException;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StampTest {

    @Test
    void naceActivoYSoloSeRetiraUnaVez() {
        Stamp stamp = Stamp.issue(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), null, 100,
                new StampArtwork(null, "Bolo", "Sala", "Girona", Instant.now()));
        assertThat(stamp.isActive()).isTrue();
        assertThat(stamp.getRevocationReason()).isNull();

        RevocationReason reason = new RevocationReason("FRAUD", null);
        stamp.revoke(reason);

        assertThat(stamp.getStatus()).isEqualTo(StampStatus.REVOKED);
        assertThat(stamp.getRevocationReason()).isEqualTo(reason);
        assertThatThrownBy(() -> stamp.revoke(reason)).isInstanceOf(StampAlreadyRevokedException.class);
    }
}
