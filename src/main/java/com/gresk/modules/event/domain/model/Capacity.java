package com.gresk.modules.event.domain.model;

import com.gresk.modules.event.domain.exception.CapacityBelowSoldException;
import com.gresk.shared.domain.exception.ValidationException;

/** Plazas de un evento: las que hay y las que quedan libres. */
public record Capacity(int total, int available) {

    public Capacity {
        if (total < 1) throw new ValidationException("INVALID_CAPACITY", "El aforo tiene que ser de al menos una plaza.");
        if (available < 0 || available > total) {
            throw new ValidationException("INVALID_CAPACITY", "Las plazas libres tienen que estar entre 0 y el aforo.");
        }
    }

    public static Capacity of(int total) {
        return new Capacity(total, total);
    }

    public int sold() {
        return total - available;
    }

    public int soldPercentage() {
        return Math.round(sold() * 100f / total);
    }

    /** Otro aforo con las mismas entradas vendidas. */
    Capacity resizedTo(int newTotal) {
        if (newTotal < sold()) throw new CapacityBelowSoldException(newTotal, sold());
        return new Capacity(newTotal, newTotal - sold());
    }
}
