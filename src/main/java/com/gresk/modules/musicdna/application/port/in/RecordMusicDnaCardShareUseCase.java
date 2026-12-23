package com.gresk.modules.musicdna.application.port.in;

/** Apunta que se ha compartido una carta. */
public interface RecordMusicDnaCardShareUseCase {

    void execute(String shareToken, String channel);
}
