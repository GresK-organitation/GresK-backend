package com.gresk.modules.discovery.application.usecase.demand;

import com.gresk.modules.discovery.api.event.DemandSignalWithdrawnEvent;
import com.gresk.modules.discovery.application.command.WithdrawDemandSignalCommand;
import com.gresk.modules.discovery.application.port.in.demand.WithdrawDemandSignalUseCase;
import com.gresk.modules.discovery.domain.model.demand.DemandSignal;
import com.gresk.modules.discovery.domain.port.out.DemandSignalRepository;
import com.gresk.shared.domain.port.out.UserTurnPort;
import com.gresk.shared.domain.valueobject.CitySlug;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
@Transactional
public class WithdrawDemandSignalService implements WithdrawDemandSignalUseCase {

    private final UserTurnPort turn;
    private final DemandSignalRepository signals;
    private final ApplicationEventPublisher events;

    @Override
    public void execute(WithdrawDemandSignalCommand command) {
        turn.take("discovery", command.userId());
        signals.find(command.artistId(), command.userId()).filter(DemandSignal::withdraw).ifPresent(signal -> {
            signals.save(signal);
            CitySlug city = signal.getCity().slug();
            events.publishEvent(new DemandSignalWithdrawnEvent(command.artistId().value(), command.userId().value(), city.value(),
                    signals.countActiveInCity(command.artistId(), city), Instant.now()));
        });
    }
}
