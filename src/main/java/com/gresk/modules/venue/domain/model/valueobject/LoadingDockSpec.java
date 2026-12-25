package com.gresk.modules.venue.domain.model.valueobject;

import com.gresk.modules.venue.domain.exception.InvalidVenueDataException;

import java.time.LocalTime;

/** Especificaciones de carga/descarga: acceso de vehículos de producción y ventana horaria permitida. */
public record LoadingDockSpec(
        double accessHeightMeters,
        double accessWidthMeters,
        double maxVehicleWeightKg,
        LocalTime windowStart,
        LocalTime windowEnd,
        int dockCount,
        String notes
) {

    public LoadingDockSpec {
        if (accessHeightMeters <= 0 || accessWidthMeters <= 0 || maxVehicleWeightKg <= 0) {
            throw new InvalidVenueDataException("Las medidas y el peso máximo del acceso deben ser mayores que 0.");
        }
        if (windowStart == null || windowEnd == null || !windowEnd.isAfter(windowStart)) {
            throw new InvalidVenueDataException("El horario de carga y descarga tiene que acabar después de empezar.");
        }
        if (dockCount < 1) {
            throw new InvalidVenueDataException("Tiene que haber al menos un muelle de carga.");
        }
    }
}
