package com.gresk.modules.logistics.domain.port.out;

import com.gresk.modules.logistics.domain.model.Tour;
import com.gresk.modules.logistics.domain.model.TourId;
import com.gresk.modules.logistics.domain.model.TourStatus;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;

import java.util.Optional;

public interface TourRepository {

    Tour save(Tour tour);

    Optional<Tour> findById(TourId id, PromoterId promoterId);

    /** La que empieza más tarde, primero. @param status {@code null} para todas */
    PageResult<Tour> findPage(PromoterId promoterId, TourStatus status, PageQuery page);
}
