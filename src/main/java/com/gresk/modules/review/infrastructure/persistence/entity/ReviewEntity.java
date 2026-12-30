package com.gresk.modules.review.infrastructure.persistence.entity;

import com.gresk.modules.review.domain.model.AttendanceVerification;
import com.gresk.modules.review.domain.model.ReviewStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "reviews")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ReviewEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Column(name = "event_id", nullable = false, updatable = false)
    private UUID eventId;

    @Column(name = "ticket_id", nullable = false, unique = true, updatable = false)
    private UUID ticketId;

    @Enumerated(EnumType.STRING)
    @Column(name = "attendance_verification", nullable = false, length = 20, updatable = false)
    private AttendanceVerification attendanceVerification;

    @Column(name = "artist_rating", nullable = false)
    private int artistRating;

    @Column(name = "sound_rating", nullable = false)
    private int soundRating;

    @Column(name = "ambience_rating", nullable = false)
    private int ambienceRating;

    @Column(name = "venue_rating", nullable = false)
    private int venueRating;

    @Column(name = "setlist_rating", nullable = false)
    private int setlistRating;

    @Column(name = "overall_rating", nullable = false)
    private int overallRating;

    @Column(name = "comment", length = 300)
    private String comment;

    @Column(name = "photo_url", length = 512)
    private String photoUrl;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "custom_attributes", columnDefinition = "jsonb", nullable = false)
    private Map<String, String> customAttributes;

    @Column(name = "points_awarded", nullable = false, updatable = false)
    private int pointsAwarded;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReviewStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private Long version;

    /** De una reseña cambian lo que escribe su autor y si está publicada. */
    public void update(ReviewEntity changed) {
        artistRating = changed.artistRating;
        soundRating = changed.soundRating;
        ambienceRating = changed.ambienceRating;
        venueRating = changed.venueRating;
        setlistRating = changed.setlistRating;
        overallRating = changed.overallRating;
        comment = changed.comment;
        photoUrl = changed.photoUrl;
        customAttributes = changed.customAttributes;
        status = changed.status;
        updatedAt = changed.updatedAt;
    }
}
