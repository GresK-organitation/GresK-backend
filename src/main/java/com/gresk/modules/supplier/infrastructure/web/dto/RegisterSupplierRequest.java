package com.gresk.modules.supplier.infrastructure.web.dto;

import com.gresk.modules.supplier.api.SupplierCategory;
import com.gresk.modules.supplier.application.command.RegisterSupplierCommand;
import com.gresk.modules.supplier.domain.model.valueobject.SupplierContact;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record RegisterSupplierRequest(
        @Schema(example = "Sonido Norte") @NotBlank @Size(max = 255) String name,
        @Schema(example = "[\"SOUND\", \"LIGHTING\"]") Set<@NotNull SupplierCategory> specialties,
        @Schema(example = "Eva Prat") @Size(max = 150) String contactName,
        @Schema(example = "eva@example.com") @Size(max = 150) String contactEmail,
        @Schema(example = "600 000 000") @Size(max = 50) String contactPhone,
        @Schema(example = "Girona") @Size(max = 150) String serviceCity) {

    public RegisterSupplierCommand toCommand() {
        return new RegisterSupplierCommand(name, specialties == null ? Set.of() : specialties,
                new SupplierContact(contactName, contactEmail, contactPhone), serviceCity);
    }
}
