package com.gresk.modules.tastemaker.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import com.gresk.modules.tastemaker.domain.model.TastemakerType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record InviteTastemakerRequest(@NotNull UUID accountId, @Schema(example = "JOURNALIST") @NotNull TastemakerType type,
                                      @Schema(example = "Radio Uno") @NotBlank @Size(max = 150) String displayName,
                                      @Size(max = 1000) String bio) {}
