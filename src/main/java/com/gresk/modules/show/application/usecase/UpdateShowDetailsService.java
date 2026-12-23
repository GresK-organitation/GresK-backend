package com.gresk.modules.show.application.usecase;

import com.gresk.modules.show.application.command.UpdateShowDetailsCommand;
import com.gresk.modules.show.application.port.in.UpdateShowDetailsUseCase;
import com.gresk.modules.show.domain.model.Show;
import com.gresk.modules.show.domain.port.out.ShowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateShowDetailsService implements UpdateShowDetailsUseCase {

    private final OwnedShows ownedShows;
    private final ShowRepository shows;

    @Override
    public Show execute(UpdateShowDetailsCommand command) {
        Show show = ownedShows.find(command.showId(), command.promoterId());
        show.updateDetails(command.name(), command.scheduledDate());
        return shows.save(show);
    }
}
