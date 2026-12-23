package com.gresk.modules.show.application.usecase;

import com.gresk.modules.show.application.command.PlaceHoldCommand;
import com.gresk.modules.show.application.port.in.PlaceHoldUseCase;
import com.gresk.modules.show.domain.model.Show;
import com.gresk.modules.show.domain.model.valueobject.HoldWindow;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class PlaceHoldService implements PlaceHoldUseCase {

    private final OwnedShows ownedShows;

    @Override
    public Show execute(PlaceHoldCommand command) {
        return ownedShows.changeStatus(command.showId(), command.promoterId(),
                show -> show.placeHold(HoldWindow.startingNow(command.duration())));
    }
}
