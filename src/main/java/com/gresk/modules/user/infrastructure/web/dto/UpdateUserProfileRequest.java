package com.gresk.modules.user.infrastructure.web.dto;

import com.gresk.modules.user.application.command.UpdateUserProfileCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.Set;

@Schema(example = """
        {"name": "Laura", "description": "Siempre en primera fila", "city": "Barcelona", "musicGenres": ["INDIE", "ROCK"]}""")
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
