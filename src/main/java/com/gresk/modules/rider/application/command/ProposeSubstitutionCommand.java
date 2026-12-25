package com.gresk.modules.rider.application.command;

import com.gresk.modules.rider.domain.model.valueobject.EquipmentEquivalence;

import java.util.UUID;

public record ProposeSubstitutionCommand(UUID riderId, UUID promoterId, UUID itemId, String alternative,
                                         EquipmentEquivalence.ProposedBy proposedBy, String notes) {}
