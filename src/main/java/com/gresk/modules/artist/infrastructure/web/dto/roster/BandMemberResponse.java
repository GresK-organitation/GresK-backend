package com.gresk.modules.artist.infrastructure.web.dto.roster;

import java.util.List;
import java.util.UUID;

/** @param roleInBand {@code null} si no se ha indicado */
public record BandMemberResponse(UUID id, UUID artistId, String name, String roleInBand, boolean active,
                                 List<IdentityDocumentResponse> documents) {}
