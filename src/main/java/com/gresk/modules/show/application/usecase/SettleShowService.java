package com.gresk.modules.show.application.usecase;

import com.gresk.modules.show.application.command.SettleShowCommand;
import com.gresk.modules.show.application.port.in.SettleShowUseCase;
import com.gresk.modules.show.domain.model.Show;
import com.gresk.modules.show.domain.model.valueobject.SettlementSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class SettleShowService implements SettleShowUseCase {

    private final OwnedShows ownedShows;

    @Override
    public Show execute(SettleShowCommand command) {
        return ownedShows.changeStatus(command.showId(), command.promoterId(), show -> show.settle(
                SettlementSummary.of(command.actualAttendance(), command.actualRevenue(), command.actualCosts())));
    }
}
