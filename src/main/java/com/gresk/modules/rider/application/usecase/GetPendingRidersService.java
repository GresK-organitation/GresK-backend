package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.rider.application.dto.PendingRider;
import com.gresk.modules.rider.application.port.in.GetPendingRidersUseCase;
import com.gresk.modules.rider.domain.model.EventRiderChecklist;
import com.gresk.modules.rider.domain.model.Rider;
import com.gresk.modules.rider.domain.port.out.ChecklistRepository;
import com.gresk.modules.rider.domain.port.out.RiderRepository;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.RiderId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetPendingRidersService implements GetPendingRidersUseCase {

    private static final Duration WINDOW = Duration.ofDays(30);
    private static final Set<EventView.Status> ANNOUNCED = Set.of(EventView.Status.PUBLISHED, EventView.Status.SOLD_OUT);

    private final ChecklistRepository checklists;
    private final RiderRepository riders;
    private final EventApi events;

    @Override
    public List<PendingRider> execute(UUID promoterId) {
        Instant now = Instant.now();
        Map<UUID, EventView> upcoming = events.findByPromoter(promoterId, now, now.plus(WINDOW)).stream()
                .filter(event -> ANNOUNCED.contains(event.status())).collect(Collectors.toMap(EventView::id, Function.identity()));
        List<EventRiderChecklist> pending = checklists.findByEvents(upcoming.keySet()).stream()
                .filter(checklist -> checklist.pendingCount() > 0).toList();
        Map<RiderId, String> names = riders.findAllByPromoter(pending.stream().map(EventRiderChecklist::getRiderId).collect(Collectors.toSet()),
                PromoterId.of(promoterId)).stream().collect(Collectors.toMap(Rider::getId, rider -> rider.getSheet().name()));
        return pending.stream().filter(checklist -> names.containsKey(checklist.getRiderId()))
                .map(checklist -> toPending(upcoming.get(checklist.getEventId().value()), checklist, names.get(checklist.getRiderId())))
                .sorted(Comparator.comparing(PendingRider::eventDate)).toList();
    }

    private static PendingRider toPending(EventView event, EventRiderChecklist checklist, String riderName) {
        return new PendingRider(event.id(), event.title(), event.date(), checklist.getRiderId().value(), riderName,
                checklist.pendingCount(), checklist.requiredCount(), checklist.completionPercent());
    }
}
