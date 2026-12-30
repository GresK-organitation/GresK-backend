package com.gresk.modules.show.application.usecase;

import com.gresk.modules.show.application.command.RunViabilitySimulationCommand;
import com.gresk.modules.show.application.port.in.RunViabilitySimulationUseCase;
import com.gresk.modules.show.domain.model.Show;
import com.gresk.modules.show.domain.model.valueobject.FinancialViabilityReport;
import com.gresk.modules.show.domain.port.out.ShowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class RunViabilitySimulationService implements RunViabilitySimulationUseCase {

    private final OwnedShows ownedShows;
    private final ShowRepository shows;

    @Override
    public FinancialViabilityReport execute(RunViabilitySimulationCommand command) {
        Show show = ownedShows.find(command.showId(), command.promoterId());
        FinancialViabilityReport report = show.simulate(command.simulation());
        shows.save(show);
        return report;
    }
}
