package com.gresk.modules.show.application.command;

import com.gresk.modules.show.domain.model.valueobject.FinancialSimulation;

import java.util.UUID;

public record RunViabilitySimulationCommand(UUID showId, UUID promoterId, FinancialSimulation simulation) {}
