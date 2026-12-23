package com.gresk.modules.tastemaker.infrastructure.web.dto;

import com.gresk.modules.tastemaker.domain.model.TastemakerType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record InviteTastemakerRequest(@NotNull UUID accountId, @NotNull TastemakerType type, @NotBlank @Size(max = 150) String displayName,
                                      @Size(max = 1000) String bio) {}
