package com.gresk.modules.artist.infrastructure.persistence.mapper.roster;

import com.gresk.modules.artist.domain.model.roster.BillingDetails;
import com.gresk.modules.artist.domain.model.roster.RosterContact;
import com.gresk.modules.artist.domain.model.roster.RosterMember;
import com.gresk.modules.artist.domain.model.roster.RosterMemberId;
import com.gresk.modules.artist.infrastructure.persistence.entity.roster.RosterMemberEntity;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Name;
import com.gresk.shared.domain.valueobject.Email;
import org.springframework.stereotype.Component;

@Component
public class RosterMemberEntityMapper {

    public RosterMember toDomain(RosterMemberEntity entity) {
        RosterContact contact = new RosterContact(Name.reconstitute(entity.getName()), entity.getRole(), entity.getPhone(),
                entity.getEmail() == null ? null : Email.reconstitute(entity.getEmail()),
                new BillingDetails(entity.getBillingLegalName(), entity.getBillingTaxId(), entity.getBillingAddress(),
                        entity.getBillingIban()));
        return RosterMember.reconstitute(RosterMemberId.of(entity.getId()), ArtistId.of(entity.getArtistId()),
                PromoterId.of(entity.getPromoterId()), contact, entity.isPrimaryContact(), entity.isActive(), entity.getCreatedAt(),
                entity.getUpdatedAt());
    }

    public RosterMemberEntity toEntity(RosterMember member) {
        RosterContact contact = member.getContact();
        return RosterMemberEntity.builder()
                .id(member.getId().value())
                .artistId(member.getArtistId().value())
                .promoterId(member.getPromoterId().value())
                .name(contact.name().value())
                .role(contact.role())
                .phone(contact.phone())
                .email(contact.email() == null ? null : contact.email().value())
                .billingLegalName(contact.billing().legalName())
                .billingTaxId(contact.billing().taxId())
                .billingAddress(contact.billing().address())
                .billingIban(contact.billing().iban())
                .primaryContact(member.isPrimary())
                .active(member.isActive())
                .createdAt(member.getCreatedAt())
                .updatedAt(member.getUpdatedAt())
                .build();
    }
}
