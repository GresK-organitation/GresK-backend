package com.gresk.modules.user.infrastructure.web.dto;

import com.gresk.modules.user.application.dto.UserDashboard;
import com.gresk.modules.user.domain.model.EventRecommendation;
import com.gresk.modules.user.domain.model.MusicRecommendation;
import com.gresk.modules.user.domain.model.UserTier;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.recommendation.RecommendationLabel;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public record UserDashboardResponse(UUID userId, String name, String description, String city, UserTier tier, int points, String avatarUrl,
                                    Set<MusicGenre> musicGenres, List<Event> events, List<Music> music) {

    /** La hora de un concierto es la de la sala, no la del servidor. */
    private static final ZoneId VENUE_ZONE = ZoneId.of("Europe/Madrid");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    @Schema(name = "RecommendedEvent")
    public record Event(UUID id, String title, String location,
                        @Schema(example = "2026-12-31") String date,
                        @Schema(example = "21:30") String time,
                        String imageUrl,
                        @Schema(example = "INDIE, ROCK") String category,
                        @Schema(description = "En euros y con el descuento aplicado", example = "18.5") String price) {

        static Event from(EventRecommendation event) {
            ZonedDateTime date = event.date().atZone(VENUE_ZONE);
            return new Event(event.eventId(), event.title(), event.location(), date.toLocalDate().toString(), date.format(TIME),
                    event.imageUrl(), event.category(),
                    event.price() == null ? "0" : event.price().stripTrailingZeros().toPlainString());
        }
    }

    @Schema(name = "RecommendedTrack")
    public record Music(String trackName, String artistName, String spotifyUrl, String imageUrl, MusicGenre genre,
                        RecommendationLabel label, boolean isGresKArtist) {

        static Music from(MusicRecommendation track) {
            return new Music(track.trackName(), track.artistName(), track.spotifyUrl(), track.imageUrl(), track.genre(),
                    track.label(), track.isGresKArtist());
        }
    }

    public static UserDashboardResponse from(UserDashboard dashboard) {
        return new UserDashboardResponse(dashboard.userId(), dashboard.name(), dashboard.description(), dashboard.city(),
                dashboard.tier(), dashboard.points(),
                dashboard.avatarUrl(), dashboard.genres(),
                dashboard.events().stream().map(Event::from).toList(),
                dashboard.music().stream().map(Music::from).toList());
    }
}
