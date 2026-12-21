package com.gresk.modules.musicdna.domain.port.out;

import com.gresk.modules.musicdna.domain.model.MusicDnaCard;
import com.gresk.shared.domain.id.UserId;

import java.util.Optional;

public interface MusicDnaCardRepository {
    MusicDnaCard save(MusicDnaCard card);

    Optional<MusicDnaCard> findByShareToken(String shareToken);

    Optional<MusicDnaCard> findLatestByUserId(UserId userId);
}
