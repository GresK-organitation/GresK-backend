package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.rider.application.command.ProposeSubstitutionCommand;
import com.gresk.modules.rider.application.port.in.ProposeSubstitutionUseCase;
import com.gresk.modules.rider.domain.model.Rider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ProposeSubstitutionService implements ProposeSubstitutionUseCase {

    private final OwnedRiders ownedRiders;

    @Override
    public Rider execute(ProposeSubstitutionCommand command) {
        return ownedRiders.change(command.riderId(), command.promoterId(), rider ->
                rider.proposeSubstitution(command.itemId(), command.alternative(), command.proposedBy(), command.notes()));
    }
}
