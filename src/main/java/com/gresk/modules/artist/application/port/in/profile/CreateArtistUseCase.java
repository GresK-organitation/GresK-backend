package com.gresk.modules.artist.application.port.in.profile;

import com.gresk.modules.artist.application.command.profile.CreateArtistCommand;
import com.gresk.modules.artist.domain.model.profile.Artist;

public interface CreateArtistUseCase {
    Artist execute(CreateArtistCommand command);
}
