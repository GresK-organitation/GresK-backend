package com.gresk.modules.musicdna.infrastructure.persistence.adapter;

import com.gresk.modules.musicdna.domain.model.MusicDnaCardId;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaCardShareRepository;
import com.gresk.modules.musicdna.infrastructure.persistence.entity.MusicDnaCardShareEventEntity;
import com.gresk.modules.musicdna.infrastructure.persistence.repository.MusicDnaCardShareEventJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@RequiredArgsConstructor
public class MusicDnaCardSharePersistenceAdapter implements MusicDnaCardShareRepository {

    private final MusicDnaCardShareEventJpaRepository jpa;

    @Override
    @Transactional
    public void record(MusicDnaCardId cardId, String channel) {
        jpa.save(new MusicDnaCardShareEventEntity(cardId.value(), channel));
    }
}
