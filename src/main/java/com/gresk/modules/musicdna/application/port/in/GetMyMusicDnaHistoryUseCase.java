package com.gresk.modules.musicdna.application.port.in;

import com.gresk.modules.musicdna.domain.model.UserMusicDna;
import com.gresk.shared.domain.id.UserId;

import java.util.List;

/** Los últimos ADN musicales calculados, el más reciente primero. */
public interface GetMyMusicDnaHistoryUseCase {

    List<UserMusicDna> execute(UserId userId, int limit);
}
