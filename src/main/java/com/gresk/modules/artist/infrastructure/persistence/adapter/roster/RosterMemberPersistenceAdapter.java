package com.gresk.modules.artist.infrastructure.persistence.adapter.roster;

import com.gresk.modules.artist.domain.model.roster.RosterMember;
import com.gresk.modules.artist.domain.model.roster.RosterMemberId;
import com.gresk.modules.artist.domain.port.out.roster.RosterMemberRepository;
import com.gresk.modules.artist.infrastructure.persistence.entity.roster.RosterMemberEntity;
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

    private final RosterMemberJpaRepository jpa;
    private final RosterMemberEntityMapper mapper;

    @Override
    @Transactional
    public RosterMember save(RosterMember member) {
        RosterMemberEntity changed = mapper.toEntity(member);
        RosterMemberEntity saved = jpa.findById(changed.getId()).orElseGet(() -> jpa.save(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<RosterMember> findById(RosterMemberId id) {
        return jpa.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public List<RosterMember> findByArtistId(ArtistId artistId) {
        return jpa.findByArtistIdOrderByCreatedAt(artistId.value()).stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean existsByArtistIdAndPromoterId(ArtistId artistId, PromoterId promoterId) {
        return jpa.existsByArtistIdAndPromoterId(artistId.value(), promoterId.value());
    }
}
