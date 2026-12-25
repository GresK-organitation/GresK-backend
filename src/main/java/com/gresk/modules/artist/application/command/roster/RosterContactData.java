package com.gresk.modules.artist.application.command.roster;

import com.gresk.modules.artist.domain.model.roster.BillingDetails;
import com.gresk.modules.artist.domain.model.roster.ContactRole;
import com.gresk.modules.artist.domain.model.roster.RosterContact;
import com.gresk.shared.domain.valueobject.Name;
import com.gresk.shared.domain.valueobject.Email;

/** Datos de contacto y facturación, tal como llegan del formulario. Solo son obligatorios los tres primeros. */
public record RosterContactData(String name, ContactRole role, String phone, String email, String billingLegalName,
                                String billingTaxId, String billingAddress, String billingIban) {

    public RosterContact toContact() {
        return new RosterContact(Name.of(name), role, phone.trim(), email == null || email.isBlank() ? null : Email.of(email),
                new BillingDetails(billingLegalName, billingTaxId, billingAddress, billingIban));
    }
}
