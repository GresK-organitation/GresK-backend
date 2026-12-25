package com.gresk.modules.setlist.application.port.in;

import com.gresk.modules.setlist.application.command.ProposeSetlistSongCommand;
import com.gresk.modules.setlist.domain.model.Setlist;

/** Propone una canción. La primera propuesta abre el setlist del concierto. */
public interface ProposeSetlistSongUseCase {

    Setlist execute(ProposeSetlistSongCommand command);
}
