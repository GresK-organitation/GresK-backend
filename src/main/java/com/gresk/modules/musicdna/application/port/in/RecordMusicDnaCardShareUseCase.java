package com.gresk.modules.musicdna.application.port.in;

import com.gresk.modules.musicdna.domain.model.ShareChannel;

/** Apunta que se ha compartido una carta, una vez por canal y día. */
public interface RecordMusicDnaCardShareUseCase {

    void execute(String shareToken, ShareChannel channel);
}
