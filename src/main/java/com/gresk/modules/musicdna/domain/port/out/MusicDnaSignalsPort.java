package com.gresk.modules.musicdna.domain.port.out;

import com.gresk.modules.musicdna.domain.model.MusicDnaSignals;
import com.gresk.shared.domain.id.UserId;

import java.time.Instant;
import java.util.List;

/** Lo que documenta la gente en reseñas y diarios. */
public interface MusicDnaSignalsPort {

    MusicDnaSignals findSignals(UserId userId);

    /** Quién ha escrito una reseña o una entrada del diario desde entonces. */
    List<UserId> findUsersActiveSince(Instant since);
}
