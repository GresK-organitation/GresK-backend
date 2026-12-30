package com.gresk.modules.musicdna.infrastructure.persistence.adapter;

import com.gresk.modules.musicdna.domain.model.MusicDnaCard;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaCardRepository;
import com.gresk.modules.musicdna.infrastructure.persistence.mapper.MusicDnaCardEntityMapper;
import com.gresk.modules.musicdna.infrastructure.persistence.repository.MusicDnaCardJpaRepository;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MusicDnaCardPersistenceAdapter implements MusicDnaCardRepository {

    private final MusicDnaCardJpaRepository jpa;
    private final MusicDnaCardEntityMapper mapper;

    @Override
    @Transactional
    public void save(MusicDnaCard card) {
        jpa.save(mapper.toEntity(card));
    }

    @Override
    public Optional<MusicDnaCard> findByShareToken(String shareToken) {
        return jpa.findByShareToken(shareToken).map(mapper::toDomain);
    }

    @Override
    public Optional<MusicDnaCard> findLatestByUserId(UserId userId) {
        return jpa.findFirstByUserIdOrderByCreatedAtDesc(userId.value()).map(mapper::toDomain);
    }
}
