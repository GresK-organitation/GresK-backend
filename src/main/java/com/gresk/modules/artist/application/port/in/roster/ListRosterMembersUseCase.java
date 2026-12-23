package com.gresk.modules.artist.application.port.in.roster;

import com.gresk.modules.artist.domain.model.roster.RosterMember;

import java.util.List;

public interface ListRosterMembersUseCase {
    List<RosterMember> execute(String artistId, String promoterId);
}
