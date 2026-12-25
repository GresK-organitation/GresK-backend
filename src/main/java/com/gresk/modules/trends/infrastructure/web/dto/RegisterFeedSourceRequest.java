package com.gresk.modules.trends.infrastructure.web.dto;

import com.gresk.modules.trends.application.command.RegisterFeedSourceCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterFeedSourceRequest(
        @Schema(example = "Mondo Sonoro") @NotBlank @Size(max = 150) String name,
        @Schema(description = "RSS o Atom", example = "https://www.example.com/feed") @NotBlank @Size(max = 2048) String feedUrl,
        @Schema(description = "La portada del medio", example = "https://www.example.com") @Size(max = 2048) String sourceUrl) {

    public RegisterFeedSourceCommand toCommand() {
        return new RegisterFeedSourceCommand(name.strip(), feedUrl.strip(), sourceUrl == null || sourceUrl.isBlank() ? null : sourceUrl.strip());
    }
}
