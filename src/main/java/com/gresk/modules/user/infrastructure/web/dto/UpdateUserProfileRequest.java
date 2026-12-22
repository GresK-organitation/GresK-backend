package com.gresk.modules.user.infrastructure.web.dto;

import com.gresk.modules.user.application.command.UpdateUserProfileCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record UpdateUserProfileRequest(
        @NotBlank @Size(max = 100) String name,
        @Size(max = 600) String description,
        @NotBlank @Size(max = 100) String city,
        @NotEmpty Set<String> musicGenres
) {

    public UpdateUserProfileCommand toCommand() {
        return new UpdateUserProfileCommand(name, description, city, musicGenres);
    }
}
