package com.gresk.modules.artist.application.port.in.roster;

import com.gresk.modules.artist.domain.model.roster.BandMember;

import java.util.List;

public interface ListBandMembersUseCase {
    List<BandMember> execute(String artistId, String promoterId);
}
