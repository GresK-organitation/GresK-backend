package com.gresk.modules.show.application.usecase;

import com.gresk.modules.show.application.command.CreateShowCommand;
import com.gresk.modules.show.application.port.in.CreateShowUseCase;
import com.gresk.modules.show.domain.model.Show;
import com.gresk.modules.show.domain.port.out.ShowRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CreateShowService implements CreateShowUseCase {

    private final ShowRepository shows;

    @Override
    public Show execute(CreateShowCommand command) {
        return shows.save(Show.create(PromoterId.of(command.promoterId()), command.name(), command.tentativeDate()));
    }
}
