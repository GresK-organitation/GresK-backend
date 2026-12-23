package com.gresk.modules.artist.domain.exception.epk;

import com.gresk.shared.domain.exception.DomainException;
import com.gresk.shared.domain.exception.ErrorCategory;

public class EpkShareLinkExpiredException extends DomainException {
    public EpkShareLinkExpiredException(String shareLinkId) {
        super(ErrorCategory.GONE, "EPK_SHARE_LINK_EXPIRED", "EPK share link expired or exhausted: " + shareLinkId);
    }
}
