package com.gresk.modules.discovery.application.port.in.profile;

/** Pone al día solo el próximo concierto de los perfiles ya calculados. */
public interface RefreshUpcomingEventFlagsUseCase {

    void execute();
}
