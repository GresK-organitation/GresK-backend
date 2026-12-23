package com.gresk.modules.musicdna.application.port.in;

import com.gresk.modules.musicdna.domain.model.UserMusicDna;
import com.gresk.shared.domain.id.UserId;

/** El ADN musical de otra persona. */
public interface GetUserMusicDnaUseCase {

    UserMusicDna execute(UserId userId);
}
