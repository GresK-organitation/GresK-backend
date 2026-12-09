package com.gresk.modules.discovery.application.command;

import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.user.domain.model.UserId;

public record WithdrawDemandSignalCommand(ArtistId artistId, UserId userId) {
}
