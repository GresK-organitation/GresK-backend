package com.gresk.modules.logistics.domain.model.valueobject;

public record EmergencyContact(String name, String role, String phone, String notes) {

    public EmergencyContact {
        name = Texts.required(name, "Indica el nombre de cada contacto");
        role = Texts.optional(role);
        phone = Texts.required(phone, "Indica el teléfono de cada contacto");
        notes = Texts.optional(notes);
    }
}
