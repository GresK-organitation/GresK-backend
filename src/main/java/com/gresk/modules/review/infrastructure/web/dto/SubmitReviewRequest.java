package com.gresk.modules.review.infrastructure.web.dto;

import com.gresk.modules.review.application.command.ReviewSheet;
import com.gresk.modules.review.application.command.SubmitReviewCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Map;
import java.util.UUID;

public record SubmitReviewRequest(
        @NotNull UUID ticketId,
        @NotNull UUID eventId,
        @NotNull @Min(1) @Max(5) Integer artistRating,
        @NotNull @Min(1) @Max(5) Integer soundRating,
        @NotNull @Min(1) @Max(5) Integer ambienceRating,
        @NotNull @Min(1) @Max(5) Integer venueRating,
        @NotNull @Min(1) @Max(5) Integer setlistRating,
        @Size(max = 300) String comment,
        @Size(max = 512) String photoUrl,
        @Size(max = 5) @Schema(description = "Pares libres, por ejemplo dresscode: formal") Map<String, String> customAttributes) {

    public SubmitReviewCommand toCommand(UUID userId) {
        return new SubmitReviewCommand(userId, ticketId, eventId, new ReviewSheet(artistRating, soundRating, ambienceRating, venueRating,
                setlistRating, comment, photoUrl, customAttributes));
    }
}
