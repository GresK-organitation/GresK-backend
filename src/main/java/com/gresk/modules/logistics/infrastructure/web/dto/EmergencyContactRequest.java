package com.gresk.modules.logistics.infrastructure.web.dto;

import com.gresk.modules.logistics.domain.model.valueobject.EmergencyContact;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EmergencyContactRequest(@NotBlank @Size(max = 255) String name, @Size(max = 100) String role,
                                      @NotBlank @Size(max = 50) String phone, @Size(max = 2000) String notes) {

    public EmergencyContact toContact() {
        return new EmergencyContact(name, role, phone, notes);
    }
}
