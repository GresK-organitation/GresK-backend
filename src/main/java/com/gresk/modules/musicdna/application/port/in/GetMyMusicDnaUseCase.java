package com.gresk.modules.musicdna.application.port.in;

import com.gresk.modules.musicdna.domain.model.UserMusicDna;
import com.gresk.shared.domain.id.UserId;

import java.util.Optional;

/** El ADN musical propio, si ya está calculado. Si está anticuado lo devuelve igual y lo pone al día en segundo plano. */
public interface GetMyMusicDnaUseCase {

    Optional<UserMusicDna> execute(UserId userId);
}
