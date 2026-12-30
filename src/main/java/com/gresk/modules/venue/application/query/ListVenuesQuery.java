package com.gresk.modules.venue.application.query;

import com.gresk.modules.venue.domain.model.valueobject.VerificationStatus;
import com.gresk.shared.domain.PageQuery;

/** {@code text} busca en el nombre y la ciudad; {@code status}, si no es {@code null}, es la cola de revisión del equipo de Gresk. */
public record ListVenuesQuery(String text, VerificationStatus status, PageQuery page) {}
