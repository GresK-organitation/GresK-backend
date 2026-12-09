package com.gresk.modules.musicdna.infrastructure.persistence.adapter;

import com.gresk.modules.musicdna.domain.model.UserMusicDna;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaHistoryRepository;
import com.gresk.modules.musicdna.infrastructure.persistence.mapper.UserMusicDnaHistoryMapper;
import com.gresk.modules.musicdna.infrastructure.persistence.repository.UserMusicDnaHistoryJpaRepository;
import com.gresk.modules.user.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JpaMusicDnaHistoryRepositoryAdapter implements MusicDnaHistoryRepository {

    private final UserMusicDnaHistoryJpaRepository repo;
    private final UserMusicDnaHistoryMapper         mapper;

    @Override
    @Transactional
    public void append(UserMusicDna dna) {
        repo.save(mapper.toEntity(dna));
    }

    @Override
    public List<UserMusicDna> findHistory(UserId userId, int limit) {
        return repo.findByUserIdOrderByCalculatedAtDesc(userId.value(), PageRequest.of(0, limit))
                .stream()
                .map(mapper::toDomain)
                .toList();
    }
}
