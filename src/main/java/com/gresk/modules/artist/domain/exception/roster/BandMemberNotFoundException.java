package com.gresk.modules.artist.domain.exception.roster;

import com.gresk.modules.artist.domain.model.roster.BandMemberId;
import com.gresk.shared.domain.exception.NotFoundException;

public class BandMemberNotFoundException extends NotFoundException {

    public BandMemberNotFoundException(BandMemberId id) {
        super("BAND_MEMBER_NOT_FOUND", "Band member not found: " + id.value());
    }
}
