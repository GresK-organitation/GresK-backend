package com.gresk.modules.discovery.application.command;

import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;

public record WithdrawDemandSignalCommand(ArtistId artistId, UserId userId) {
}
