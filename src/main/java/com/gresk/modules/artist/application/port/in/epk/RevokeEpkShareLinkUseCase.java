package com.gresk.modules.artist.application.port.in.epk;

import java.util.UUID;

/** Retira un enlace antes de que caduque. */
public interface RevokeEpkShareLinkUseCase {

    void execute(UUID artistId, UUID shareLinkId, UUID promoterId);
}
