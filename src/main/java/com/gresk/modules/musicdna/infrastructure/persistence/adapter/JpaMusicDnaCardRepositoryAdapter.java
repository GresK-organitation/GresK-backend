package com.gresk.modules.musicdna.infrastructure.persistence.adapter;

import com.gresk.modules.musicdna.domain.model.MusicDnaCard;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaCardRepository;
import com.gresk.modules.musicdna.infrastructure.persistence.mapper.MusicDnaCardMapper;
import com.gresk.modules.musicdna.infrastructure.persistence.repository.MusicDnaCardJpaRepository;
import com.gresk.modules.user.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JpaMusicDnaCardRepositoryAdapter implements MusicDnaCardRepository {

    private final MusicDnaCardJpaRepository repo;
    private final MusicDnaCardMapper        mapper;

    @Override
    @Transactional
    public MusicDnaCard save(MusicDnaCard card) {
        return mapper.toDomain(repo.save(mapper.toEntity(card)));
    }

    @Override
    public Optional<MusicDnaCard> findByShareToken(String shareToken) {
        return repo.findByShareToken(shareToken).map(mapper::toDomain);
    }

    @Override
    public Optional<MusicDnaCard> findLatestByUserId(UserId userId) {
        return repo.findFirstByUserIdOrderByCreatedAtDesc(userId.value()).map(mapper::toDomain);
    }
}
