package com.gresk.modules.artist.domain.exception.epk;

import com.gresk.modules.artist.domain.model.epk.EpkShareLinkId;
import com.gresk.shared.domain.exception.DomainException;
import com.gresk.shared.domain.exception.ErrorCategory;

public class EpkShareLinkRevokedException extends DomainException {

    public EpkShareLinkRevokedException(EpkShareLinkId id) {
        super(ErrorCategory.GONE, "EPK_SHARE_LINK_REVOKED", "EPK share link has been revoked: " + id.value());
    }
}
