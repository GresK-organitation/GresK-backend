package com.gresk.modules.tastemaker.application.port.in;

import java.util.UUID;

/** Un administrador retira el perfil de un creador. */
public interface RevokeTastemakerUseCase {

    void execute(UUID tastemakerId);
}
