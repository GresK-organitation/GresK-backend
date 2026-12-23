package com.gresk.modules.rider.infrastructure.persistence.entity;

import com.gresk.modules.rider.domain.model.valueobject.EquipmentEquivalence;
import com.gresk.modules.rider.domain.model.valueobject.SubstitutionStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class EquivalenceEmbeddable {

    @Column(name = "equiv_requested_spec") private String requestedSpec;
    @Column(name = "equiv_proposed_alternative") private String proposedAlternative;

    @Enumerated(EnumType.STRING)
    @Column(name = "equiv_status", length = 20)
    private SubstitutionStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "equiv_proposed_by", length = 20)
    private EquipmentEquivalence.ProposedBy proposedBy;

    @Column(name = "equiv_notes", columnDefinition = "TEXT") private String notes;
    @Column(name = "equiv_proposed_at") private Instant proposedAt;
    @Column(name = "equiv_decided_at") private Instant decidedAt;
}
