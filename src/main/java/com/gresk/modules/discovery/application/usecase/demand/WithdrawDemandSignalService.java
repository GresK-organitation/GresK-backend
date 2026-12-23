package com.gresk.modules.discovery.application.usecase.demand;

import com.gresk.modules.discovery.application.port.in.demand.WithdrawDemandSignalUseCase;
import com.gresk.modules.discovery.api.event.DemandSignalWithdrawnEvent;
import com.gresk.modules.discovery.application.command.WithdrawDemandSignalCommand;
import com.gresk.modules.discovery.domain.model.demand.DemandSignal;
import com.gresk.modules.discovery.domain.port.out.DemandSignalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

/** Retira la señal "Bring Them" de un usuario para un artista. Idempotente: si no existe o ya está retirada, no hace nada. */
@Service
@RequiredArgsConstructor
public class WithdrawDemandSignalService implements WithdrawDemandSignalUseCase {

    private final DemandSignalRepository demandSignalRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    @Override
    public void execute(WithdrawDemandSignalCommand command) {
        Optional<DemandSignal> existing =
                demandSignalRepository.findByArtistAndUser(command.artistId(), command.userId());
        if (existing.isEmpty() || !existing.get().isActive()) {
            return;
        }

        DemandSignal signal = existing.get();
        signal.withdraw();
        demandSignalRepository.save(signal);

        long cityActive = demandSignalRepository.countActiveByArtistAndCity(command.artistId(), signal.getCity().slug());
        eventPublisher.publishEvent(new DemandSignalWithdrawnEvent(
                this, command.artistId().value(), command.userId().value(), signal.getCity().slug().value(),
                cityActive, Instant.now()));

    }
}
