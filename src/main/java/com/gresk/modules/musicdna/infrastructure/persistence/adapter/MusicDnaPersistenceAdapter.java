package com.gresk.modules.musicdna.infrastructure.persistence.adapter;

import com.gresk.modules.musicdna.domain.model.UserMusicDna;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaRepository;
import com.gresk.modules.musicdna.infrastructure.persistence.entity.MusicDnaSnapshot;
import com.gresk.modules.musicdna.infrastructure.persistence.entity.UserMusicDnaEntity;
import com.gresk.modules.musicdna.infrastructure.persistence.entity.UserMusicDnaHistoryEntity;
import com.gresk.modules.musicdna.infrastructure.persistence.mapper.UserMusicDnaEntityMapper;
import com.gresk.modules.musicdna.infrastructure.persistence.repository.UserMusicDnaHistoryJpaRepository;
import com.gresk.modules.musicdna.infrastructure.persistence.repository.UserMusicDnaJpaRepository;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MusicDnaPersistenceAdapter implements MusicDnaRepository {

    private final UserMusicDnaJpaRepository current;
    private final UserMusicDnaHistoryJpaRepository history;
    private final UserMusicDnaEntityMapper mapper;

    @Override
    @Transactional
    public void save(UserMusicDna dna) {
        UUID userId = dna.userId().value();
        MusicDnaSnapshot snapshot = mapper.toSnapshot(dna);
        UserMusicDnaEntity entity = current.findByUserId(userId).orElseGet(() -> new UserMusicDnaEntity(userId));
        entity.replaceWith(snapshot);
        current.save(entity);
        history.save(new UserMusicDnaHistoryEntity(userId, snapshot));
    }

    @Override
    public Optional<UserMusicDna> findByUserId(UserId userId) {
        return current.findByUserId(userId.value()).map(this::toDomain);
    }

    @Override
    public List<UserMusicDna> findByUserIds(Collection<UserId> userIds) {
        return current.findByUserIdIn(userIds.stream().map(UserId::value).toList()).stream().map(this::toDomain).toList();
    }

    @Override
    public List<UserMusicDna> findHistory(UserId userId, int limit) {
        return history.findByUserIdOrderBySnapshotCalculatedAtDesc(userId.value(), Limit.of(limit)).stream()
                .map(row -> mapper.toDomain(row.getUserId(), row.getSnapshot())).toList();
    }

    private UserMusicDna toDomain(UserMusicDnaEntity entity) {
        return mapper.toDomain(entity.getUserId(), entity.getSnapshot());
    }
}
