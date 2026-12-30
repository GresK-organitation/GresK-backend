package com.gresk.modules.promoter.domain.port.out;

import com.gresk.modules.promoter.domain.model.RecentArtist;
import com.gresk.shared.domain.id.PromoterId;

import java.util.List;

public interface RecentArtistsPort {

    /** Los artistas que ha programado, primero los del concierto creado más tarde. */
    List<RecentArtist> findRecent(PromoterId promoterId, int limit);
}
