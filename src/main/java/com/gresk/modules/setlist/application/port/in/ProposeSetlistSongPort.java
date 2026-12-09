package com.gresk.modules.setlist.application.port.in;

import com.gresk.modules.setlist.application.usecase.ProposeSetlistSongCommand;
import com.gresk.modules.setlist.domain.model.Setlist;

public interface ProposeSetlistSongPort {
    Setlist execute(ProposeSetlistSongCommand command);
}
