package com.gresk.modules.artist.infrastructure.persistence.adapter.roster;

import com.gresk.modules.artist.domain.model.roster.BandMember;
import com.gresk.modules.artist.domain.model.roster.BandMemberId;
import com.gresk.modules.artist.domain.port.out.roster.BandMemberRepository;
import com.gresk.modules.artist.infrastructure.persistence.entity.roster.BandMemberEntity;
import com.gresk.modules.artist.infrastructure.persistence.mapper.roster.BandMemberEntityMapper;
import com.gresk.modules.artist.infrastructure.persistence.repository.roster.BandMemberJpaRepository;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BandMemberPersistenceAdapter implements BandMemberRepository {

    private final BandMemberJpaRepository jpa;
    private final BandMemberEntityMapper mapper;

    @Override
    @Transactional
    public BandMember save(BandMember member) {
        BandMemberEntity changed = mapper.toEntity(member);
        BandMemberEntity saved = jpa.findById(changed.getId()).orElseGet(() -> jpa.save(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<BandMember> findById(BandMemberId id) {
        return jpa.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public List<BandMember> findAllById(Collection<BandMemberId> ids) {
        return jpa.findAllById(ids.stream().map(BandMemberId::value).toList()).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<BandMember> findByArtistId(ArtistId artistId) {
        return jpa.findByArtistIdOrderByCreatedAt(artistId.value()).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<BandMemberId> findIdsWithDocumentsExpiringBy(LocalDate day) {
        return jpa.findIdsWithDocumentsExpiringBy(day).stream().map(BandMemberId::of).toList();
    }
}
