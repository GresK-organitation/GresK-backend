package com.gresk.modules.rider.application.command;

import com.gresk.modules.rider.domain.model.valueobject.SoundCheck;
import com.gresk.modules.rider.domain.model.valueobject.StaffMember;
import com.gresk.modules.rider.domain.model.valueobject.StageDimensions;
import com.gresk.modules.rider.domain.model.valueobject.StageElement;

import java.util.List;
import java.util.UUID;

/**
 * Los datos generales del rider. La prueba de sonido y las notas se sustituyen siempre; el resto, si es {@code null}, se queda como estaba.
 */
public record UpdateRiderCommand(UUID riderId, UUID promoterId, String name, SoundCheck soundCheck, List<StaffMember> staff,
                                 StageDimensions stageDimensions, List<StageElement> stageElements, String additionalNotes,
                                 String hospitalityNotes) {}
