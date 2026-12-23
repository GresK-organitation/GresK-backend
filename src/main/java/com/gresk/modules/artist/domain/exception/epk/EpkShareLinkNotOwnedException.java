package com.gresk.modules.artist.domain.exception.epk;

import com.gresk.shared.domain.exception.ForbiddenException;

public class EpkShareLinkNotOwnedException extends ForbiddenException {
    public EpkShareLinkNotOwnedException() {
        super("EPK_SHARE_LINK_NOT_OWNED", "EPK share link does not belong to this promoter");
    }
}
