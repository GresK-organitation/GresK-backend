package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.rider.application.port.in.SendRiderAlertsUseCase;
import com.gresk.modules.rider.domain.model.EventRiderChecklist;
import com.gresk.modules.rider.domain.model.RiderAlert;
import com.gresk.modules.rider.domain.port.out.ChecklistRepository;
import com.gresk.modules.rider.domain.port.out.RiderAlertRepository;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionOperations;

import java.time.Duration;
import java.time.Instant;

/** Una transacción por concierto: si una falla, los demás avisos salen igual. */
@Slf4j
@Service
@RequiredArgsConstructor
public class SendRiderAlertsService implements SendRiderAlertsUseCase {

    private static final Duration WINDOW = Duration.ofHours(72);

    private final ChecklistRepository checklists;
    private final RiderAlertRepository alerts;
    private final EventApi events;
    private final TransactionOperations transaction;

    @Override
    public void execute() {
        Instant now = Instant.now();
        for (EventView event : events.findAnnounced(now, now.plus(WINDOW))) {
            try {
                transaction.executeWithoutResult(status -> alert(event));
            } catch (RuntimeException e) {
                log.error("No se ha podido avisar del rider pendiente del evento {}", event.id(), e);
            }
        }
    }

    private void alert(EventView event) {
        checklists.findByEvent(new EventId(event.id())).filter(EventRiderChecklist::needsAlert).ifPresent(checklist -> {
            alerts.save(RiderAlert.create(PromoterId.of(event.promoterId()), checklist, event.title()));
            checklist.markAlertSent();
            checklists.save(checklist);
        });
    }
}
