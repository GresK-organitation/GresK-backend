package com.gresk.modules.user.domain.port.in;

import com.gresk.modules.user.application.dto.UserDashboardDTO;
import com.gresk.shared.domain.id.UserId;

import java.util.UUID;

public interface GetUserDashboardUseCase {
    UserDashboardDTO execute(UUID userId);
}
