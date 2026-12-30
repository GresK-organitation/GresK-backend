package com.gresk.modules.promoter.application.usecase;

import com.gresk.modules.promoter.application.port.in.GetPromoterEventsUseCase;
import com.gresk.modules.promoter.domain.model.PromoterEvent;
import com.gresk.modules.promoter.domain.port.out.PromoterEventsPort;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetPromoterEventsService implements GetPromoterEventsUseCase {

    private final PromoterEventsPort events;

    @Override
    public List<PromoterEvent> execute(UUID promoterId) {
        return events.findAll(PromoterId.of(promoterId));
    }
}
