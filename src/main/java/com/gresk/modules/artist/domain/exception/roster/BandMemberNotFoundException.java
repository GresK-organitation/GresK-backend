package com.gresk.modules.artist.domain.exception.roster;

import com.gresk.shared.domain.exception.NotFoundException;

public class BandMemberNotFoundException extends NotFoundException {
    public BandMemberNotFoundException(String bandMemberId) {
        super("BAND_MEMBER_NOT_FOUND", "Band member not found: " + bandMemberId);
    }
}
