package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.rider.application.port.in.MarkRiderAlertReadUseCase;
import com.gresk.modules.rider.domain.exception.RiderAlertNotFoundException;
import com.gresk.modules.rider.domain.model.AlertId;
import com.gresk.modules.rider.domain.model.RiderAlert;
import com.gresk.modules.rider.domain.port.out.RiderAlertRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class MarkRiderAlertReadService implements MarkRiderAlertReadUseCase {

    private final RiderAlertRepository alerts;

    @Override
    public RiderAlert execute(UUID alertId, UUID promoterId) {
        RiderAlert alert = alerts.findByIdAndPromoter(new AlertId(alertId), PromoterId.of(promoterId))
                .orElseThrow(() -> new RiderAlertNotFoundException(alertId));
        alert.markRead();
        return alerts.save(alert);
    }
}
