package com.gresk.modules.setlist.infrastructure.persistence;

import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.setlist.domain.model.Setlist;
import com.gresk.modules.setlist.domain.model.SetlistId;
import com.gresk.modules.setlist.domain.port.out.SetlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JpaSetlistAdapter implements SetlistRepository {

    private final SpringDataSetlistRepository repo;
    private final SetlistMapper               mapper;

    @Override
    @Transactional
    public Setlist save(Setlist setlist) {
        return mapper.toDomain(repo.save(mapper.toEntity(setlist)));
    }

    @Override
    public Optional<Setlist> findById(SetlistId id) {
        return repo.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public Optional<Setlist> findByEventId(EventId eventId) {
        return repo.findByEventId(eventId.value()).map(mapper::toDomain);
    }
}
