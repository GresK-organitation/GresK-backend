package com.gresk.modules.artist.application.port.in.roster;

import com.gresk.modules.artist.domain.model.roster.RosterMember;

import java.util.UUID;

/** Marca como inactivo a alguien del equipo sin borrar sus datos. */
public interface DeactivateRosterMemberUseCase {

    RosterMember execute(UUID artistId, UUID rosterMemberId, UUID promoterId);
}
