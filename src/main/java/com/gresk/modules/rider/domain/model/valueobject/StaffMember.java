package com.gresk.modules.rider.domain.model.valueobject;

import com.gresk.modules.rider.domain.exception.InvalidRiderDataException;

/** Alguien que viaja con el artista. */
public record StaffMember(String role, String name) {

    public StaffMember {
        if (role == null || role.isBlank() || name == null || name.isBlank()) {
            throw new InvalidRiderDataException("Indica el rol y el nombre de cada persona del equipo");
        }
    }
}
