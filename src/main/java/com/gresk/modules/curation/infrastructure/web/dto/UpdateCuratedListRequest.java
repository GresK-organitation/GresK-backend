package com.gresk.modules.curation.infrastructure.web.dto;

import com.gresk.modules.curation.domain.model.ListVisibility;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateCuratedListRequest(@NotBlank @Size(max = 120) String title, @Size(max = 500) String description,
                                       @NotNull ListVisibility visibility) {}
