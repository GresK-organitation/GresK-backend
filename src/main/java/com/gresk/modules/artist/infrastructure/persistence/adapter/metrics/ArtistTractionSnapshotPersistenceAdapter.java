package com.gresk.modules.artist.infrastructure.persistence.adapter.metrics;

import com.gresk.modules.artist.domain.model.metrics.ArtistTractionSnapshot;
import com.gresk.modules.artist.domain.port.out.metrics.ArtistTractionSnapshotRepository;
import com.gresk.modules.artist.infrastructure.persistence.mapper.metrics.ArtistTractionSnapshotEntityMapper;
import com.gresk.modules.artist.infrastructure.persistence.repository.metrics.ArtistTractionSnapshotJpaRepository;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ArtistTractionSnapshotPersistenceAdapter implements ArtistTractionSnapshotRepository {

    private final ArtistTractionSnapshotJpaRepository jpaRepository;
    private final ArtistTractionSnapshotEntityMapper        mapper;

    @Override
    @Transactional
    public void save(ArtistTractionSnapshot snapshot) {
        jpaRepository.save(mapper.toEntity(snapshot));
    }

    @Override
    @Transactional
    public void deleteOlderThan(LocalDate cutoff) {
        jpaRepository.deleteBySnapshotDateBefore(cutoff);
    }

    @Override
    public Optional<ArtistTractionSnapshot> findLatestByArtistId(ArtistId artistId) {
        return jpaRepository.findTopByArtistIdOrderBySnapshotDateDesc(artistId.value()).map(mapper::toDomain);
    }
}
