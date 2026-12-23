package com.gresk.modules.artist.infrastructure.web.dto.roster;

import jakarta.validation.constraints.NotBlank;

public record AddBandMemberRequest(
        @NotBlank String name,
        @NotBlank String roleInBand
) {}
