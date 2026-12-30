package com.gresk.modules.artist.infrastructure.persistence.mapper.roster;

import com.gresk.modules.artist.domain.model.roster.BandMember;
import com.gresk.modules.artist.domain.model.roster.BandMemberId;
import com.gresk.modules.artist.infrastructure.persistence.entity.roster.BandMemberEntity;
import com.gresk.modules.artist.infrastructure.persistence.entity.roster.IdentityDocumentEmbeddable;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.IdentityDocument;
import com.gresk.shared.domain.valueobject.Name;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.stream.Collectors;

@Component
public class BandMemberEntityMapper {

    public BandMember toDomain(BandMemberEntity entity) {
        return BandMember.reconstitute(BandMemberId.of(entity.getId()), ArtistId.of(entity.getArtistId()),
                PromoterId.of(entity.getPromoterId()), Name.reconstitute(entity.getName()), entity.getRoleInBand(),
                entity.getDocuments().stream().map(BandMemberEntityMapper::toDomain).toList(), entity.isActive(),
                entity.getCreatedAt(), entity.getUpdatedAt());
    }

    public BandMemberEntity toEntity(BandMember member) {
        return BandMemberEntity.builder()
                .id(member.getId().value())
                .artistId(member.getArtistId().value())
                .promoterId(member.getPromoterId().value())
                .name(member.getName().value())
                .roleInBand(member.getRoleInBand())
                .documents(member.getDocuments().stream().map(BandMemberEntityMapper::toEmbeddable)
                        .collect(Collectors.toCollection(ArrayList::new)))
                .active(member.isActive())
                .createdAt(member.getCreatedAt())
                .updatedAt(member.getUpdatedAt())
                .build();
    }

    private static IdentityDocument toDomain(IdentityDocumentEmbeddable document) {
        return new IdentityDocument(document.getType(), document.getDocumentNumber(), document.getIssuingCountry(),
                document.getExpiryDate());
    }

    private static IdentityDocumentEmbeddable toEmbeddable(IdentityDocument document) {
        return IdentityDocumentEmbeddable.builder()
                .type(document.type())
                .documentNumber(document.documentNumber())
                .issuingCountry(document.issuingCountry())
                .expiryDate(document.expiryDate())
                .build();
    }
}
