package com.gresk.modules.promoter.application.port.in;

import com.gresk.modules.promoter.application.command.RegisterPromoterCommand;
import com.gresk.shared.domain.id.PromoterId;

public interface RegisterPromoterPort {
    PromoterId execute(RegisterPromoterCommand command);
}
