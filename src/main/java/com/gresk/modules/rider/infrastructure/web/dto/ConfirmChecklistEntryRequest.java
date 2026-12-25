package com.gresk.modules.rider.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

public record ConfirmChecklistEntryRequest(@Schema(example = "Lo pone la sala") @Size(max = 2000) String confirmedNotes) {}
