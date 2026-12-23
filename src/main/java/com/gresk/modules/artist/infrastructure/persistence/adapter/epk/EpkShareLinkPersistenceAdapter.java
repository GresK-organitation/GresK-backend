package com.gresk.modules.artist.infrastructure.persistence.adapter.epk;

import com.gresk.modules.artist.domain.model.epk.EpkShareLink;
import com.gresk.modules.artist.domain.model.epk.EpkShareLinkId;
import com.gresk.modules.artist.domain.port.out.epk.EpkShareLinkRepository;
import com.gresk.modules.artist.infrastructure.persistence.entity.epk.EpkShareLinkEntity;
import com.gresk.modules.artist.infrastructure.persistence.mapper.epk.EpkShareLinkEntityMapper;
import com.gresk.modules.artist.infrastructure.persistence.repository.epk.EpkShareLinkJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EpkShareLinkPersistenceAdapter implements EpkShareLinkRepository {

    private final EpkShareLinkJpaRepository jpa;
    private final EpkShareLinkEntityMapper mapper;

    @Override
    @Transactional
    public EpkShareLink save(EpkShareLink link) {
        EpkShareLinkEntity changed = mapper.toEntity(link);
        EpkShareLinkEntity saved = jpa.findById(changed.getId()).orElseGet(() -> jpa.save(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<EpkShareLink> findById(EpkShareLinkId id) {
        return jpa.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    @Transactional
    public Optional<EpkShareLink> findByTokenForUpdate(String token) {
        return jpa.findByTokenForUpdate(token).map(mapper::toDomain);
    }
}
