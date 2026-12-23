package com.gresk.modules.artist.domain.exception.epk;

import com.gresk.modules.artist.domain.model.epk.EpkShareLinkId;
import com.gresk.shared.domain.exception.DomainException;
import com.gresk.shared.domain.exception.ErrorCategory;

public class EpkShareLinkExpiredException extends DomainException {

    public EpkShareLinkExpiredException(EpkShareLinkId id) {
        super(ErrorCategory.GONE, "EPK_SHARE_LINK_EXPIRED", "EPK share link expired or exhausted: " + id.value());
    }
}
