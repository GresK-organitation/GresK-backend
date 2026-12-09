package com.gresk.modules.venue.domain;

import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.modules.venue.domain.model.Venue;
import com.gresk.modules.venue.domain.model.valueobject.VerificationStatus;
import com.gresk.shared.domain.valueobject.Address;
import com.gresk.shared.domain.valueobject.City;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VenueVerificationTest {

    private static final Address ADDRESS = new Address("Calle Mayor 1", City.of("Madrid"), "España");

    private final PromoterId creator = PromoterId.generate();
    private final String otherPromoter = UUID.randomUUID().toString();
    private final String adminId = UUID.randomUUID().toString();

    @Test
    void venueProposedByPromoterStartsPendingAndIsEditableOnlyByItsCreatorAndAdmins() {
        Venue venue = Venue.propose(creator, "Sala Apolo", ADDRESS, null, null);

        assertEquals(VerificationStatus.PENDING_VERIFICATION, venue.getVerificationStatus());
        assertTrue(venue.canTechnicalSheetBeEditedBy(creator.toString(), false));
        assertFalse(venue.canTechnicalSheetBeEditedBy(otherPromoter, false));
        assertTrue(venue.canTechnicalSheetBeEditedBy(adminId, true));
    }

    @Test
    void verifyingLocksTheTechnicalSheetForPromotersButNotForAdmins() {
        Venue venue = Venue.propose(creator, "Sala Apolo", ADDRESS, null, null);

        venue.verify(adminId);

        assertTrue(venue.isVerified());
        assertEquals(adminId, venue.getVerifiedBy());
        assertNotNull(venue.getVerifiedAt());
        assertFalse(venue.canTechnicalSheetBeEditedBy(creator.toString(), false));
        assertTrue(venue.canTechnicalSheetBeEditedBy(adminId, true));
    }

    @Test
    void venueRegisteredByAdminIsBornVerifiedWithoutPromoterCreator() {
        Venue venue = Venue.registerVerified(adminId, "WiZink Center", ADDRESS, null, null);

        assertTrue(venue.isVerified());
        assertNull(venue.getCreatedByPromoterId());
        assertFalse(venue.canTechnicalSheetBeEditedBy(otherPromoter, false));
    }
}
