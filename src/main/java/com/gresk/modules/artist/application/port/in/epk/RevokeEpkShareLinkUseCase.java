package com.gresk.modules.artist.application.port.in.epk;

public interface RevokeEpkShareLinkUseCase {
    void execute(String shareLinkId, String promoterId);
}
