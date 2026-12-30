package com.gresk.modules.logistics.application.usecase;

import com.gresk.modules.logistics.application.port.in.ListToursUseCase;
import com.gresk.modules.logistics.domain.model.Tour;
import com.gresk.modules.logistics.domain.model.TourStatus;
import com.gresk.modules.logistics.domain.port.out.TourRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListToursService implements ListToursUseCase {

    private final TourRepository tours;

    @Override
    public PageResult<Tour> execute(UUID promoterId, TourStatus status, PageQuery page) {
        return tours.findPage(PromoterId.of(promoterId), status, page);
    }
}
