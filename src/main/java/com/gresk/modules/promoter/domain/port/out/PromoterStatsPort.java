package com.gresk.modules.promoter.domain.port.out;

import com.gresk.modules.promoter.domain.model.PromoterStats;
import com.gresk.shared.domain.id.PromoterId;

public interface PromoterStatsPort {

    /** Todo a cero si aún no tiene conciertos. */
    PromoterStats statsOf(PromoterId promoterId);
}
