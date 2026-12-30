package com.gresk.modules.musicdna.application.port.in;

import com.gresk.modules.musicdna.domain.model.MusicDnaCard;
import com.gresk.shared.domain.id.UserId;

/** La carta para compartir el ADN musical propio. Si ya hay una del mismo cálculo, es esa. */
public interface GenerateMusicDnaCardUseCase {

    MusicDnaCard execute(UserId userId);
}
