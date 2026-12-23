package com.gresk.modules.musicdna.domain.port.out;

import com.gresk.modules.musicdna.domain.model.MusicDnaCardId;
import com.gresk.modules.musicdna.domain.model.ShareChannel;

import java.time.LocalDate;

/** Por dónde y qué días se ha compartido cada carta. */
public interface MusicDnaCardShareRepository {

    /** Lo apunta una vez por carta, canal y día. Repetirlo el mismo día no hace nada. */
    void record(MusicDnaCardId cardId, ShareChannel channel, LocalDate day);
}
