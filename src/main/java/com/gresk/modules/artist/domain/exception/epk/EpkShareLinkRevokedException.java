package com.gresk.modules.artist.domain.exception.epk;

import com.gresk.shared.domain.exception.DomainException;
import com.gresk.shared.domain.exception.ErrorCategory;

public class EpkShareLinkRevokedException extends DomainException {
    public EpkShareLinkRevokedException(String shareLinkId) {
        super(ErrorCategory.GONE, "EPK_SHARE_LINK_REVOKED", "EPK share link has been revoked: " + shareLinkId);
    }
}
