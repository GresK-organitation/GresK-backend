package com.gresk.modules.venue.application.port.in;

import com.gresk.modules.venue.application.command.UpdateMunicipalLicenseCommand;
import com.gresk.modules.venue.domain.model.Venue;

/** Añade una licencia, o sustituye la que hubiera del mismo tipo. Solo el equipo de Gresk. */
public interface UpdateMunicipalLicenseUseCase {

    Venue execute(UpdateMunicipalLicenseCommand command);
}
