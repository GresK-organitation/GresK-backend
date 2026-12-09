package com.gresk.modules.musicdna.domain.port.out;

import com.gresk.modules.musicdna.domain.model.MusicDnaCardId;

public interface MusicDnaCardShareEventRepository {
    void record(MusicDnaCardId cardId, String channel);
}
