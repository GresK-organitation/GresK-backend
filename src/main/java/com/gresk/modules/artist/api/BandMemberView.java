package com.gresk.modules.artist.api;

import com.gresk.shared.domain.valueobject.IdentityDocument;

import java.util.List;
import java.util.UUID;

/** @param roleInBand {@code null} si no se ha indicado */
public record BandMemberView(UUID id, String name, String roleInBand, List<IdentityDocument> documents) {}
