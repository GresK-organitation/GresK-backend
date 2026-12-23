package com.gresk.modules.musicdna.application.usecase;

import com.gresk.modules.musicdna.domain.model.MusicDnaCard;
import com.gresk.modules.musicdna.domain.model.UserMusicDna;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaCardRepository;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaRepository;
import com.gresk.shared.domain.id.UserId;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** El ADN musical y sus cartas en memoria. */
final class InMemoryMusicDna implements MusicDnaRepository {

    private final List<UserMusicDna> saved = new ArrayList<>();
    final Cards cards = new Cards();

    @Override
    public void save(UserMusicDna dna) {
        saved.addFirst(dna);
    }

    @Override
    public Optional<UserMusicDna> findByUserId(UserId userId) {
        return findHistory(userId, 1).stream().findFirst();
    }

    @Override
    public List<UserMusicDna> findByUserIds(Collection<UserId> userIds) {
        return userIds.stream().flatMap(id -> findByUserId(id).stream()).toList();
    }

    @Override
    public List<UserMusicDna> findHistory(UserId userId, int limit) {
        return saved.stream().filter(dna -> dna.userId().equals(userId)).limit(limit).toList();
    }

    static final class Cards implements MusicDnaCardRepository {

        private final List<MusicDnaCard> saved = new ArrayList<>();
        RuntimeException failure;

        @Override
        public void save(MusicDnaCard card) {
            if (failure != null) throw failure;
            saved.addFirst(card);
        }

        @Override
        public Optional<MusicDnaCard> findByShareToken(String shareToken) {
            return saved.stream().filter(card -> card.shareToken().equals(shareToken)).findFirst();
        }

        @Override
        public Optional<MusicDnaCard> findLatestByUserId(UserId userId) {
            return saved.stream().filter(card -> card.userId().equals(userId)).findFirst();
        }
    }
}
