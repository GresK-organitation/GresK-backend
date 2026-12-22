package com.gresk.modules.setlist.infrastructure.persistence.adapter;

import com.gresk.modules.setlist.domain.model.Setlist;
import com.gresk.modules.setlist.domain.port.out.SetlistRepository;
import com.gresk.modules.setlist.infrastructure.persistence.entity.SetlistEntity;
import com.gresk.modules.setlist.infrastructure.persistence.mapper.SetlistEntityMapper;
import com.gresk.modules.setlist.infrastructure.persistence.repository.SetlistJpaRepository;
import com.gresk.shared.domain.id.EventId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SetlistPersistenceAdapter implements SetlistRepository {

    private final SetlistJpaRepository jpa;
    private final SetlistEntityMapper mapper;

    @Override
    public Optional<Setlist> findByEvent(EventId eventId) {
        return jpa.findWithSongs(eventId.value()).map(mapper::toDomain);
    }

    @Override
    @Transactional
    public Optional<Setlist> findByEventForUpdate(EventId eventId) {
        return jpa.findWithLock(eventId.value()).map(mapper::toDomain);
    }

    @Override
    @Transactional
    public Setlist openForUpdate(EventId eventId) {
        Setlist opened = Setlist.openFor(eventId);
        jpa.insertIfMissing(opened.getId().value(), eventId.value(), opened.getCreatedAt());
        return findByEventForUpdate(eventId).orElseThrow();
    }

    @Override
    @Transactional
    public Setlist save(Setlist setlist) {
        SetlistEntity entity = jpa.findById(setlist.getId().value()).orElseThrow();
        mapper.update(entity, setlist);
        jpa.flush();
        return mapper.toDomain(entity);
    }
}
