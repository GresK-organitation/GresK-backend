package com.gresk.modules.artist.application.port.in.roster;

import com.gresk.modules.artist.domain.model.roster.RosterMember;

import java.util.List;
import java.util.UUID;

/** El equipo de representación de un artista propio, también quien está inactivo. */
public interface ListRosterMembersUseCase {

    List<RosterMember> execute(UUID artistId, UUID promoterId);
}
