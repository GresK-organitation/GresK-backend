package com.gresk.modules.artist.application.port.in.roster;

import com.gresk.modules.artist.application.command.roster.UpdateRosterMemberCommand;
import com.gresk.modules.artist.domain.model.roster.RosterMember;

/** Cambia todos los datos de alguien del equipo; también sirve para volver a activarlo. */
public interface UpdateRosterMemberUseCase {

    RosterMember execute(UpdateRosterMemberCommand command);
}
