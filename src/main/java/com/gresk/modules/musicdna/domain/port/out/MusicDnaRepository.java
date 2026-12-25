package com.gresk.modules.musicdna.domain.port.out;

import com.gresk.modules.musicdna.domain.model.UserMusicDna;
import com.gresk.shared.domain.id.UserId;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** El ADN musical de cada persona y todos los que ha tenido. */
public interface MusicDnaRepository {

    /** Sustituye al actual y lo añade al histórico. */
    void save(UserMusicDna dna);

    Optional<UserMusicDna> findByUserId(UserId userId);

    /** Los que haya: quien no lo tiene calculado no aparece. */
    List<UserMusicDna> findByUserIds(Collection<UserId> userIds);

    /** Los últimos cálculos, el más reciente primero. */
    List<UserMusicDna> findHistory(UserId userId, int limit);
}
