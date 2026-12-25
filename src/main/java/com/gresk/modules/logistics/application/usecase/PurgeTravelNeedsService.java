package com.gresk.modules.logistics.application.usecase;

import com.gresk.modules.logistics.application.port.in.PurgeTravelNeedsUseCase;
import com.gresk.modules.logistics.domain.model.TravelParty;
import com.gresk.modules.logistics.domain.port.out.TravelPartyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class PurgeTravelNeedsService implements PurgeTravelNeedsUseCase {

    private final TravelPartyRepository travelParties;

    @Override
    @Transactional
    public int execute(LocalDate today) {
        return travelParties.deleteNeedsOfToursEndedBy(today.minus(TravelParty.NEEDS_RETENTION));
    }
}
