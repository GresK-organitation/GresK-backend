package com.gresk.modules.musicdna.domain.port.out;

import com.gresk.modules.musicdna.domain.model.UserMusicDna;
import com.gresk.modules.user.domain.model.UserId;

import java.util.List;

/**
 * Histórico append-only de snapshots del ADN Musical, para poder mostrar
 * su evolución en el tiempo. A diferencia de {@link MusicDnaRepository}
 * (1 fila por usuario, se sobreescribe), aquí cada recálculo añade una
 * fila nueva y ninguna se borra ni se actualiza.
 */
public interface MusicDnaHistoryRepository {
    void append(UserMusicDna dna);

    List<UserMusicDna> findHistory(UserId userId, int limit);
}
