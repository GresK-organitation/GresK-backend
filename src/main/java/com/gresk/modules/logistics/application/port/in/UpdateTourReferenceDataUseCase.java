package com.gresk.modules.logistics.application.port.in;

import com.gresk.modules.logistics.domain.model.Tour;
import com.gresk.modules.logistics.domain.model.valueobject.EmergencyContact;
import com.gresk.modules.logistics.domain.model.valueobject.PointOfInterest;

import java.util.List;
import java.util.UUID;

/** Sustituye los contactos de emergencia y los sitios de interés. */
public interface UpdateTourReferenceDataUseCase {

    Tour execute(UUID tourId, UUID promoterId, List<EmergencyContact> contacts, List<PointOfInterest> places);
}
