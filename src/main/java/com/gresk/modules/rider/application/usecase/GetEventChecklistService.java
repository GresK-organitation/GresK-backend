package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.rider.application.dto.ChecklistReview;
import com.gresk.modules.rider.application.port.in.GetEventChecklistUseCase;
import com.gresk.modules.rider.domain.model.EventRiderChecklist;
import com.gresk.modules.rider.domain.model.valueobject.ChecklistChanges;
import com.gresk.modules.rider.domain.port.out.RiderRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetEventChecklistService implements GetEventChecklistUseCase {

    private final OwnedChecklists ownedChecklists;
    private final RiderRepository riders;

    @Override
    public ChecklistReview execute(UUID eventId, UUID promoterId) {
        EventRiderChecklist checklist = ownedChecklists.find(eventId, promoterId);
        ChecklistChanges changes = riders.findByIdAndPromoter(checklist.getRiderId(), PromoterId.of(promoterId))
                .map(checklist::changesAgainst).orElse(ChecklistChanges.NONE);
        return new ChecklistReview(checklist, changes);
    }
}
