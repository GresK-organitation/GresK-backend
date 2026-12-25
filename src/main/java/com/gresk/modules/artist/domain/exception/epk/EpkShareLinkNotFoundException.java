package com.gresk.modules.artist.domain.exception.epk;

import com.gresk.shared.domain.exception.NotFoundException;

/** El mensaje no lleva el token: quien lo tenga puede descargar el fichero. */
public class EpkShareLinkNotFoundException extends NotFoundException {

    public EpkShareLinkNotFoundException() {
        super("EPK_SHARE_LINK_NOT_FOUND", "EPK share link not found");
    }
}
