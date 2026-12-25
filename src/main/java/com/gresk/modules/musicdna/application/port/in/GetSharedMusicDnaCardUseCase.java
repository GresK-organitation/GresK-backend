package com.gresk.modules.musicdna.application.port.in;

import com.gresk.modules.musicdna.domain.model.MusicDnaCard;

/** La carta que hay detrás de un enlace compartido. */
public interface GetSharedMusicDnaCardUseCase {

    MusicDnaCard execute(String shareToken);
}
