package com.gresk.modules.logistics.application.port.in;

import com.gresk.modules.logistics.domain.model.Tour;
import com.gresk.modules.logistics.domain.model.TourStatus;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** Las giras de la promotora, la que empieza más tarde primero. */
public interface ListToursUseCase {

    /** @param status {@code null} para todas */
    PageResult<Tour> execute(UUID promoterId, TourStatus status, PageQuery page);
}
