package com.gresk.modules.artist.infrastructure.persistence.adapter.roster;

import com.gresk.modules.artist.domain.model.roster.BandMember;
import com.gresk.modules.artist.domain.model.roster.BandMemberId;
import com.gresk.modules.artist.domain.port.out.roster.BandMemberRepository;
import com.gresk.modules.artist.infrastructure.persistence.mapper.roster.BandMemberEntityMapper;
import com.gresk.modules.artist.infrastructure.persistence.repository.roster.BandMemberJpaRepository;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BandMemberPersistenceAdapter implements BandMemberRepository {

    private final BandMemberJpaRepository jpaRepository;
    private final BandMemberEntityMapper        mapper;

    @Override
    @Transactional
    public BandMember save(BandMember member) {
        return jpaRepository.findById(member.getId().value())
                .map(entity -> {
                    entity.updateProfile(member.getName().value(), member.getRoleInBand(), member.isActive());
                    entity.replaceDocuments(mapper.toEmbeddableDocuments(member.getDocuments()));
                    return mapper.toDomain(jpaRepository.save(entity));
                })
                .orElseGet(() -> mapper.toDomain(jpaRepository.save(mapper.toEntity(member))));
    }

    @Override
    public Optional<BandMember> findById(BandMemberId id) {
        return jpaRepository.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public Optional<BandMember> findByIdAndPromoterId(BandMemberId id, PromoterId promoterId) {
        return jpaRepository.findByIdAndPromoterId(id.value(), promoterId.value()).map(mapper::toDomain);
    }

    @Override
    public List<BandMember> findAllById(Collection<BandMemberId> ids) {
        return jpaRepository.findAllById(ids.stream().map(BandMemberId::value).toList()).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<BandMember> findAllByArtistId(ArtistId artistId) {
        return jpaRepository.findByArtistId(artistId.value()).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<BandMember> findAllActiveWithDocuments() {
        return jpaRepository.findByActiveTrue().stream().map(mapper::toDomain).toList();
    }

    @Override
    @Transactional
    public void deleteById(BandMemberId id) {
        jpaRepository.deleteById(id.value());
    }
}
