package com.gresk.modules.artist.infrastructure.web;

import com.gresk.modules.artist.domain.model.valueobject.ArtistStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateArtistStatusRequest(@NotNull ArtistStatus status) {}
