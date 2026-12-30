package com.gresk.modules.artist.infrastructure.persistence.adapter.metrics;

import com.gresk.modules.artist.domain.model.metrics.ArtistTractionSnapshot;
import com.gresk.modules.artist.domain.port.out.metrics.ArtistTractionSnapshotRepository;
import com.gresk.modules.artist.infrastructure.persistence.mapper.metrics.ArtistSnapshotEntityMapper;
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

    private final ArtistTractionSnapshotJpaRepository jpa;
    private final ArtistSnapshotEntityMapper mapper;

    @Override
    @Transactional
    public void save(ArtistTractionSnapshot snapshot) {
        jpa.save(mapper.toEntity(snapshot));
    }

    @Override
    public boolean existsFor(ArtistId artistId, LocalDate date) {
        return jpa.existsByArtistIdAndSnapshotDate(artistId.value(), date);
    }

    @Override
    public Optional<ArtistTractionSnapshot> findLatestByArtistId(ArtistId artistId) {
        return jpa.findFirstByArtistIdOrderBySnapshotDateDesc(artistId.value()).map(mapper::toDomain);
    }

    @Override
    @Transactional
    public int deleteOlderThan(LocalDate cutoff) {
        return jpa.deleteOlderThan(cutoff);
    }
}
