package com.gresk.modules.email.domain.model;

import com.gresk.modules.email.EmailFixtures;
import com.gresk.modules.email.domain.model.valueobject.NegotiationChange;
import com.gresk.modules.email.domain.model.valueobject.NegotiationSnapshot;
import com.gresk.modules.email.domain.model.valueobject.NegotiationStatus;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ThreadNegotiationTest {

    @Test
    void losCambiosSeAcumulanSinRepetirseYPorFecha() {
        EmailMessage last = EmailFixtures.received("Alquiler", "2.400");
        ThreadNegotiation negotiation = ThreadNegotiation.start(EmailFixtures.PROMOTER, "thread-1", "Alquiler");
        NegotiationChange late = change("2.000", "2.400", Instant.parse("2026-12-02T10:00:00Z"));
        NegotiationChange early = change("1.800", "2.000", Instant.parse("2026-12-01T10:00:00Z"));

        assertThat(negotiation.isUpToDateWith(last)).isFalse();
        negotiation.update(snapshot("Sube", late), last, 2);
        negotiation.update(snapshot("Sube otra vez", change("2.000", "2.400", Instant.now()), early), last, 3);

        assertThat(negotiation.getChanges()).containsExactly(early, late);
        assertThat(negotiation.getSummary()).isEqualTo("Sube otra vez");
        assertThat(negotiation.getMessageCount()).isEqualTo(3);
        assertThat(negotiation.isUpToDateWith(last)).isTrue();
    }

    private static NegotiationSnapshot snapshot(String summary, NegotiationChange... changes) {
        return new NegotiationSnapshot(summary, NegotiationStatus.OPEN, List.of(), List.of(changes), List.of("Contestar"));
    }

    private static NegotiationChange change(String from, String to, Instant at) {
        return new NegotiationChange("alquiler", "Alquiler", from, to, null, at, null);
    }
}
