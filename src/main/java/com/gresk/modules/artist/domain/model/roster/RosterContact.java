package com.gresk.modules.artist.domain.model.roster;

import com.gresk.shared.domain.valueobject.Name;
import com.gresk.shared.domain.valueobject.Email;

import java.util.Objects;

/**
 * Cómo localizar y facturar a alguien del equipo de representación.
 *
 * @param email {@code null} si no se ha indicado
 */
public record RosterContact(Name name, ContactRole role, String phone, Email email, BillingDetails billing) {

    public RosterContact {
        Objects.requireNonNull(name);
        Objects.requireNonNull(role);
        Objects.requireNonNull(phone);
        Objects.requireNonNull(billing);
    }
}
