package com.gresk.modules.logistics.application.port.in;

import com.gresk.modules.logistics.domain.model.TourBook;

import java.util.UUID;

/** Compone el libro de gira con las fechas, sus horarios, los trayectos, los hoteles y los documentos que caducan. */
public interface GenerateTourBookUseCase {

    TourBook execute(UUID tourId, UUID promoterId);
}
