package com.gresk.modules.venue.application.port.in;

import com.gresk.modules.venue.domain.model.Venue;
import com.gresk.modules.venue.domain.model.valueobject.VerificationStatus;

import java.util.List;

public interface ListVenuesUseCase {
    /** {@code status} opcional: filtra por estado de verificación (cola de revisión del ADMIN). */
    List<Venue> execute(String query, VerificationStatus status);
}
