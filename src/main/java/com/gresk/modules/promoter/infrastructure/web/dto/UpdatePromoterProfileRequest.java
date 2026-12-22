package com.gresk.modules.promoter.infrastructure.web.dto;

import com.gresk.modules.promoter.application.command.UpdatePromoterProfileCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Set;

/** @param musicalGenres si no se manda, se quedan los que tiene */
public record UpdatePromoterProfileRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Size(max = 100) String city,
        @NotBlank @Size(max = 100) String country,
        @NotBlank @Size(max = 255) String address,
        @Size(max = 500) String description,
        Set<String> musicalGenres
) {
    public UpdatePromoterProfileCommand toCommand() {
        return new UpdatePromoterProfileCommand(name, address, city, country, description, musicalGenres);
    }
}
