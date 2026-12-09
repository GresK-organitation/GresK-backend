package com.gresk.modules.setlist.application.port.in;

import com.gresk.modules.setlist.application.usecase.UpvoteSetlistSongCommand;
import com.gresk.modules.setlist.domain.model.Setlist;

public interface UpvoteSetlistSongPort {
    Setlist execute(UpvoteSetlistSongCommand command);
}
