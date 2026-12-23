package com.gresk.modules.artist.infrastructure.persistence.adapter.roster;

import com.gresk.modules.artist.domain.model.roster.RosterMember;
import com.gresk.modules.artist.domain.model.roster.RosterMemberId;
import com.gresk.modules.artist.domain.port.out.roster.RosterMemberRepository;
import com.gresk.modules.artist.infrastructure.persistence.mapper.roster.RosterMemberEntityMapper;
import com.gresk.modules.artist.infrastructure.persistence.repository.roster.RosterMemberJpaRepository;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RosterMemberPersistenceAdapter implements RosterMemberRepository {

    private final RosterMemberJpaRepository jpaRepository;
    private final RosterMemberEntityMapper        mapper;

    @Override
    @Transactional
    public RosterMember save(RosterMember member) {
        return jpaRepository.findById(member.getId().value())
                .map(entity -> {
                    entity.updateContactInfo(member.getName().value(), member.getRole(),
                            member.getPhone(), member.getEmail() != null ? member.getEmail().value() : null);
                    var billing = member.getBillingDetails();
                    entity.updateBilling(billing != null ? billing.legalName() : null,
                            billing != null ? billing.taxId() : null,
                            billing != null ? billing.billingAddress() : null,
                            billing != null ? billing.iban() : null);
                    entity.updateFlags(member.isPrimary(), member.isActive());
                    return mapper.toDomain(jpaRepository.save(entity));
                })
                .orElseGet(() -> mapper.toDomain(jpaRepository.save(mapper.toEntity(member))));
    }

    @Override
    public Optional<RosterMember> findById(RosterMemberId id) {
        return jpaRepository.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public Optional<RosterMember> findByIdAndPromoterId(RosterMemberId id, PromoterId promoterId) {
        return jpaRepository.findByIdAndPromoterId(id.value(), promoterId.value()).map(mapper::toDomain);
    }

    @Override
    public List<RosterMember> findAllByArtistId(ArtistId artistId) {
        return jpaRepository.findByArtistId(artistId.value()).stream().map(mapper::toDomain).toList();
    }

    @Override
    @Transactional
    public void deleteById(RosterMemberId id) {
        jpaRepository.deleteById(id.value());
    }

    @Override
    public boolean existsByArtistIdAndPromoterId(ArtistId artistId, PromoterId promoterId) {
        return jpaRepository.existsByArtistIdAndPromoterId(artistId.value(), promoterId.value());
    }
}
