package com.gresk.modules.contract.infrastructure.web.dto;

import jakarta.validation.constraints.Size;

public record BlueprintClauseDto(@Size(max = 255) String title, @Size(max = 50_000) String content) {}
