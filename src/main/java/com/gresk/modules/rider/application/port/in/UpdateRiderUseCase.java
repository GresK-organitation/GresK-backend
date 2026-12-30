package com.gresk.modules.rider.application.port.in;

import com.gresk.modules.rider.application.command.UpdateRiderCommand;
import com.gresk.modules.rider.domain.model.Rider;

public interface UpdateRiderUseCase {

    Rider execute(UpdateRiderCommand command);
}
