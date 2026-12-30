package com.gresk.modules.user.application.port.in;

import com.gresk.modules.user.application.dto.UserDashboard;

import java.util.UUID;

/** El inicio de un fan, con hasta tres conciertos y tres canciones que le pueden gustar. */
public interface GetUserDashboardUseCase {

    UserDashboard execute(UUID userId);
}
