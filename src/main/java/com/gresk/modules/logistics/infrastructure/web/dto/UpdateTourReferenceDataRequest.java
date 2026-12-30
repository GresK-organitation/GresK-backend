package com.gresk.modules.logistics.infrastructure.web.dto;

import com.gresk.modules.logistics.domain.model.valueobject.EmergencyContact;
import com.gresk.modules.logistics.domain.model.valueobject.PointOfInterest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record UpdateTourReferenceDataRequest(@Size(max = 100) List<@NotNull @Valid EmergencyContactRequest> emergencyContacts,
                                             @Size(max = 200) List<@NotNull @Valid PointOfInterestRequest> pointsOfInterest) {

    public List<EmergencyContact> toContacts() {
        return emergencyContacts == null ? List.of() : emergencyContacts.stream().map(EmergencyContactRequest::toContact).toList();
    }

    public List<PointOfInterest> toPlaces() {
        return pointsOfInterest == null ? List.of() : pointsOfInterest.stream().map(PointOfInterestRequest::toPlace).toList();
    }
}
