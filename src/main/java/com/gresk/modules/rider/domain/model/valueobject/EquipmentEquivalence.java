package com.gresk.modules.rider.domain.model.valueobject;

import com.gresk.modules.rider.domain.exception.InvalidRiderDataException;
import com.gresk.modules.rider.domain.exception.SubstitutionAlreadyDecidedException;

import java.time.Instant;

/** Alternativa a un ítem que no se puede conseguir tal como se pide. Se decide una sola vez. */
public record EquipmentEquivalence(String requestedSpec, String proposedAlternative, SubstitutionStatus status, ProposedBy proposedBy,
                                   String notes, Instant proposedAt, Instant decidedAt) {

    public enum ProposedBy { PROMOTER, ARTIST_MANAGEMENT }

    public EquipmentEquivalence {
        if (proposedAlternative == null || proposedAlternative.isBlank()) {
            throw new InvalidRiderDataException("Indica qué alternativa propones");
        }
    }

    public static EquipmentEquivalence propose(String requestedSpec, String proposedAlternative, ProposedBy proposedBy, String notes) {
        return new EquipmentEquivalence(requestedSpec, proposedAlternative, SubstitutionStatus.PROPOSED, proposedBy, notes, Instant.now(), null);
    }

    public EquipmentEquivalence decide(boolean approve) {
        if (status != SubstitutionStatus.PROPOSED) throw new SubstitutionAlreadyDecidedException();
        return new EquipmentEquivalence(requestedSpec, proposedAlternative, approve ? SubstitutionStatus.APPROVED : SubstitutionStatus.REJECTED,
                proposedBy, notes, proposedAt, Instant.now());
    }

    public boolean isApproved() {
        return status == SubstitutionStatus.APPROVED;
    }
}
