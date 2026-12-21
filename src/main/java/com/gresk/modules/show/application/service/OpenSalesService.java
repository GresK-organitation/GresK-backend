package com.gresk.modules.show.application.service;

import com.gresk.modules.show.application.command.OpenSalesCommand;
import com.gresk.modules.show.application.port.in.OpenSalesUseCase;
import com.gresk.modules.show.domain.exception.IncompleteShowException;
import com.gresk.modules.show.domain.exception.InvalidShowStatusTransitionException;
import com.gresk.modules.show.domain.model.Show;
import com.gresk.modules.show.domain.model.ShowLogEntry;
import com.gresk.modules.show.domain.model.ShowStatus;
import com.gresk.modules.show.domain.port.out.MarketplaceListingPort;
import com.gresk.modules.show.domain.port.out.ShowLogRepositoryPort;
import com.gresk.modules.show.domain.port.out.ShowRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class OpenSalesService implements OpenSalesUseCase {

    private final ShowRepositoryPort showRepository;
    private final ShowLogRepositoryPort showLogRepository;
    private final MarketplaceListingPort marketplaceListingPort;

    @Override
    public Show execute(OpenSalesCommand command) {
        Show show = ShowLookup.findOwned(showRepository, command.showId(), command.promoterId());
        ShowStatus from = show.getStatus();

        if (!from.canTransitionTo(ShowStatus.EN_VENTA)) {
            throw new InvalidShowStatusTransitionException(from, ShowStatus.EN_VENTA);
        }
        if (show.getVenueBooking() == null || show.getFinancialSimulation() == null) {
            throw new IncompleteShowException("Para abrir la venta falta el recinto con su aforo o la simulación de viabilidad");
        }
        if (show.getLinkedMarketplaceEventId() == null) {
            throw new IncompleteShowException(
                    "Para abrir la venta, completa antes la ficha pública (precio, aforo y ubicación)");
        }

        marketplaceListingPort.publish(show.getLinkedMarketplaceEventId(), command.promoterId());
        show.openSales(show.getLinkedMarketplaceEventId());
        Show saved = showRepository.save(show);

        showLogRepository.save(ShowLogEntry.statusChange(saved.getId(), command.promoterId(), from, saved.getStatus()));
        return saved;
    }
}
