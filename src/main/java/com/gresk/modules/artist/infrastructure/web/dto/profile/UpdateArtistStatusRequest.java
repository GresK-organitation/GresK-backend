package com.gresk.modules.artist.infrastructure.web.dto.profile;

import com.gresk.modules.artist.domain.model.profile.ArtistStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateArtistStatusRequest(@NotNull ArtistStatus status) {}
