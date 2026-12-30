package com.gresk.modules.artist.infrastructure.web.mapper.roster;

import com.gresk.modules.artist.domain.model.roster.BandMember;
import com.gresk.modules.artist.domain.model.roster.BillingDetails;
import com.gresk.modules.artist.domain.model.roster.RosterContact;
import com.gresk.modules.artist.domain.model.roster.RosterMember;
import com.gresk.modules.artist.infrastructure.web.dto.roster.BandMemberResponse;
import com.gresk.modules.artist.infrastructure.web.dto.roster.IdentityDocumentResponse;
import com.gresk.modules.artist.infrastructure.web.dto.roster.RosterMemberResponse;
import com.gresk.shared.domain.valueobject.IdentityDocument;
import org.springframework.stereotype.Component;

@Component
public class RosterWebMapper {

    public RosterMemberResponse toResponse(RosterMember member) {
        RosterContact contact = member.getContact();
        BillingDetails billing = contact.billing();
        return new RosterMemberResponse(member.getId().value(), member.getArtistId().value(), contact.name().value(), contact.role(),
                contact.phone(), contact.email() == null ? null : contact.email().value(), billing.legalName(), billing.taxId(),
                billing.address(), billing.iban(), member.isPrimary(), member.isActive());
    }

    public BandMemberResponse toResponse(BandMember member) {
        return new BandMemberResponse(member.getId().value(), member.getArtistId().value(), member.getName().value(),
                member.getRoleInBand(), member.isActive(), member.getDocuments().stream().map(RosterWebMapper::toResponse).toList());
    }

    private static IdentityDocumentResponse toResponse(IdentityDocument document) {
        return new IdentityDocumentResponse(document.type(), document.documentNumber(), document.issuingCountry(),
                document.expiryDate());
    }
}
