package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.modules.rider.application.command.UpdateRiderCommand;
import com.gresk.modules.rider.domain.exception.RiderNotFoundException;
import com.gresk.modules.rider.domain.exception.RiderNotOwnedException;
import com.gresk.modules.rider.domain.model.RiderId;
import com.gresk.modules.rider.domain.model.StageElementType;
import com.gresk.modules.rider.domain.model.TechnicalRider;
import com.gresk.modules.rider.domain.model.valueobject.StageDimensions;
import com.gresk.modules.rider.domain.model.valueobject.StageElement;
import com.gresk.modules.rider.domain.model.valueobject.StaffMember;
import com.gresk.modules.rider.domain.port.out.RiderRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdateRiderUseCase {

    private final RiderRepositoryPort riderRepository;

    @Transactional
    public TechnicalRider execute(UpdateRiderCommand command) {
        TechnicalRider rider = riderRepository.findById(RiderId.of(command.riderId()))
                .orElseThrow(() -> new RiderNotFoundException(command.riderId()));

        if (!rider.getPromoterId().equals(PromoterId.of(command.promoterId()))) {
            throw new RiderNotOwnedException(command.riderId());
        }

        // Reemplaza los datos generales: un campo vacío se borra. Si no se envían, se conservan
        // el nombre, el personal, las dimensiones y el plano.
        if (command.name() != null && !command.name().isBlank()) rider.withName(command.name().trim());
        rider.withSoundCheck(command.soundCheckDurationMinutes(), blankToNull(command.soundCheckNotes()));
        rider.withAdditionalNotes(blankToNull(command.additionalNotes()));
        rider.withHospitalityNotes(blankToNull(command.hospitalityNotes()));

        if (command.staff() != null) {
            rider.withStaff(command.staff().stream()
                    .map(s -> new StaffMember(s.role(), s.name())).toList());
        }
        if (command.stageDimensions() != null) {
            UpdateRiderCommand.StageDimensionsData sd = command.stageDimensions();
            rider.withStageDimensions(new StageDimensions(
                    sd.widthMeters(), sd.depthMeters(), sd.minHeightMeters(),
                    sd.powerOutlets(), Boolean.TRUE.equals(sd.hasDrumRiser())));
        }
        if (command.stageElements() != null) {
            rider.withStageElements(command.stageElements().stream()
                    .map(e -> new StageElement(e.elementId(),
                            StageElementType.valueOf(e.type()),
                            e.xPercent(), e.yPercent(),
                            e.rotationDegrees(), e.label())).toList());
        }

        return riderRepository.save(rider);
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s;
    }
}
