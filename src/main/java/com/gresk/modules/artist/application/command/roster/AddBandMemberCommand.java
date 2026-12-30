package com.gresk.modules.artist.application.command.roster;

import java.util.UUID;

/** @param roleInBand {@code null} si no se sabe todavía */
public record AddBandMemberCommand(UUID artistId, UUID promoterId, String name, String roleInBand) {}
