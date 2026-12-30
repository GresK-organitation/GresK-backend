package com.gresk.modules.promoter.infrastructure.web.dto;

import com.gresk.modules.promoter.domain.model.CityDemandLead;

import java.util.UUID;

/** @param verifiedAttendeeShare de 0 a 1 */
public record CityDemandLeadResponse(UUID artistId, String artistName, String imageUrl, String citySlug, String cityDisplayName,
                                     long activeCount, long verifiedAttendeeCount, double verifiedAttendeeShare) {

    public static CityDemandLeadResponse from(CityDemandLead lead) {
        return new CityDemandLeadResponse(lead.artistId(), lead.artistName(), lead.imageUrl(), lead.citySlug(),
                lead.cityDisplayName(), lead.activeCount(), lead.verifiedAttendeeCount(), lead.verifiedAttendeeShare());
    }
}
