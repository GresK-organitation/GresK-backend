package com.gresk.modules.booking.domain.model.valueobject;

import com.gresk.modules.booking.domain.exception.InvalidBookingDataException;

/**
 * Una zona: la ciudad o, si tiene radio, su región entera. No se miden distancias porque un recinto sin ficha no tiene coordenadas.
 *
 * @param region   puede ser {@code null}
 * @param radiusKm puede ser {@code null}
 */
public record Territory(String country, String region, String city, Double radiusKm) {

    public Territory {
        if (country == null || country.isBlank()) throw new InvalidBookingDataException("Indica el país");
        if (city == null || city.isBlank()) throw new InvalidBookingDataException("Indica la ciudad");
        if (radiusKm != null && radiusKm <= 0) throw new InvalidBookingDataException("El radio debe ser mayor que 0");
    }

    public boolean overlaps(Territory other) {
        if (!country.equalsIgnoreCase(other.country)) return false;
        if (city.equalsIgnoreCase(other.city)) return true;
        return (radiusKm != null || other.radiusKm != null) && region != null && region.equalsIgnoreCase(other.region);
    }
}
