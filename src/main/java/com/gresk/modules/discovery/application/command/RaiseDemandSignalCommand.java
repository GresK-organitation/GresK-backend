package com.gresk.modules.discovery.application.command;

import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.discovery.domain.model.valueobject.DemandSource;
import com.gresk.modules.user.domain.model.UserId;

public record RaiseDemandSignalCommand(ArtistId artistId, UserId userId, DemandSource source) {
}
