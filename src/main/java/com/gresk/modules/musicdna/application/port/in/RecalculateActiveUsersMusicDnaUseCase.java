package com.gresk.modules.musicdna.application.port.in;

/** Recalcula el ADN musical de quien ha documentado algún concierto en los últimos 7 días. */
public interface RecalculateActiveUsersMusicDnaUseCase {

    void execute();
}
