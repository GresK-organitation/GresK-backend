package com.gresk.modules.artist.infrastructure.web.dto.profile;

import com.gresk.modules.artist.domain.model.profile.ArtistStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record UpdateArtistStatusRequest(@Schema(example = "NEGOTIATING") @NotNull ArtistStatus status) {}
