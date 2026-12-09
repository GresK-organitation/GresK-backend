package com.gresk.modules.musicdna.infrastructure.persistence.adapter;

import com.gresk.modules.musicdna.domain.model.MusicDnaCardId;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaCardShareEventRepository;
import com.gresk.modules.musicdna.infrastructure.persistence.entity.MusicDnaCardShareEventEntity;
import com.gresk.modules.musicdna.infrastructure.persistence.repository.MusicDnaCardShareEventJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class JpaMusicDnaCardShareEventRepositoryAdapter implements MusicDnaCardShareEventRepository {

    private final MusicDnaCardShareEventJpaRepository repo;

    @Override
    @Transactional
    public void record(MusicDnaCardId cardId, String channel) {
        repo.save(MusicDnaCardShareEventEntity.builder()
                .id(UUID.randomUUID())
                .cardId(cardId.value())
                .channel(channel)
                .sharedAt(Instant.now())
                .build());
    }
}
