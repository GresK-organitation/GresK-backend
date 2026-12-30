package com.gresk.modules.review.infrastructure.web.dto;

import com.gresk.modules.review.application.command.ReviewSheet;
import com.gresk.modules.review.application.command.UpdateReviewCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Map;
import java.util.UUID;

@Schema(example = """
        {"artistRating": 5, "soundRating": 4, "ambienceRating": 5, "venueRating": 4, "setlistRating": 5,
         "comment": "Sonaron mejor que en el disco"}""")
public record UpdateReviewRequest(
        @NotNull @Min(1) @Max(5) Integer artistRating,
        @NotNull @Min(1) @Max(5) Integer soundRating,
        @NotNull @Min(1) @Max(5) Integer ambienceRating,
        @NotNull @Min(1) @Max(5) Integer venueRating,
        @NotNull @Min(1) @Max(5) Integer setlistRating,
        @Size(max = 300) String comment,
        @Size(max = 512) String photoUrl,
        @Size(max = 5) Map<String, String> customAttributes) {

    public UpdateReviewCommand toCommand(UUID reviewId, UUID userId) {
        return new UpdateReviewCommand(reviewId, userId, new ReviewSheet(artistRating, soundRating, ambienceRating, venueRating,
                setlistRating, comment, photoUrl, customAttributes));
    }
}
