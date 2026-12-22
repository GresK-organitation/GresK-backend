package com.gresk.modules.setlist.application.port.in;

import com.gresk.modules.setlist.application.command.UpvoteSetlistSongCommand;
import com.gresk.modules.setlist.domain.model.Setlist;

/** Vota una canción propuesta, una vez por persona. */
public interface UpvoteSetlistSongUseCase {

    Setlist execute(UpvoteSetlistSongCommand command);
}
