package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.rider.application.command.UpdateRiderCommand;
import com.gresk.modules.rider.application.port.in.UpdateRiderUseCase;
import com.gresk.modules.rider.domain.model.Rider;
import com.gresk.modules.rider.domain.model.valueobject.RiderSheet;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateRiderService implements UpdateRiderUseCase {

    private final OwnedRiders ownedRiders;

    @Override
    public Rider execute(UpdateRiderCommand command) {
        return ownedRiders.change(command.riderId(), command.promoterId(), rider -> rider.update(merge(rider.getSheet(), command)));
    }

    private static RiderSheet merge(RiderSheet current, UpdateRiderCommand command) {
        return new RiderSheet(command.name() == null || command.name().isBlank() ? current.name() : command.name(), command.soundCheck(),
                command.staff() == null ? current.staff() : command.staff(),
                command.stageDimensions() == null ? current.stageDimensions() : command.stageDimensions(),
                command.stageElements() == null ? current.stageElements() : command.stageElements(),
                command.additionalNotes(), command.hospitalityNotes());
    }
}
