package com.gresk.modules.logistics.domain.model.valueobject;

import com.gresk.shared.domain.valueobject.Name;

/** Los datos de una persona del equipo. @param defaultRole su puesto habitual */
public record CrewProfile(Name name, String defaultRole, String contactPhone, String contactEmail) {

    public CrewProfile {
        Texts.present(name, "Indica el nombre");
        defaultRole = Texts.required(defaultRole, "Indica el puesto");
        contactPhone = Texts.optional(contactPhone);
        contactEmail = Texts.optional(contactEmail);
    }
}
