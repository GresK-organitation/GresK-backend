package com.gresk.modules.promoter.application.port.in;

import com.gresk.shared.domain.id.PromoterId;

public interface VerifyPromoterPort {
    void execute(PromoterId id);
}
