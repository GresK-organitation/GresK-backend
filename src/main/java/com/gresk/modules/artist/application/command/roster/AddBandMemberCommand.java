package com.gresk.modules.artist.application.command.roster;

public record AddBandMemberCommand(
        String artistId,
        String promoterId,
        String name,
        String roleInBand
) {}
