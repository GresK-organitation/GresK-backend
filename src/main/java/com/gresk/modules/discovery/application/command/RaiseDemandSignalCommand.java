package com.gresk.modules.discovery.application.command;

import com.gresk.shared.domain.id.ArtistId;
import com.gresk.modules.discovery.domain.model.valueobject.DemandSource;
import com.gresk.shared.domain.id.UserId;

public record RaiseDemandSignalCommand(ArtistId artistId, UserId userId, DemandSource source) {
}
