package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.rider.application.port.in.GetRiderAlertsUseCase;
import com.gresk.modules.rider.domain.model.RiderAlert;
import com.gresk.modules.rider.domain.port.out.RiderAlertRepository;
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
public class GetRiderAlertsService implements GetRiderAlertsUseCase {

    private final RiderAlertRepository alerts;

    @Override
    public PageResult<RiderAlert> execute(UUID promoterId, PageQuery page) {
        return alerts.findUnread(PromoterId.of(promoterId), page);
    }
}
