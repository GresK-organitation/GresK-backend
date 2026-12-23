package com.gresk.modules.artist.domain.exception.epk;

import com.gresk.shared.domain.exception.NotFoundException;

public class EpkShareLinkNotFoundException extends NotFoundException {
    public EpkShareLinkNotFoundException(String token) {
        super("EPK_SHARE_LINK_NOT_FOUND", "EPK share link not found or invalid token: " + token);
    }
}
