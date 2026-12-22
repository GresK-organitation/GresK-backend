package com.gresk.modules.review.domain.model;

import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.ReviewId;
import com.gresk.shared.domain.id.TicketId;
import com.gresk.shared.domain.id.UserId;

import java.time.Instant;

/** La valoración de un concierto. Hay como mucho una por entrada. */
public final class Review {

    private static final int BASE_POINTS = 50;
    private static final int COMMENT_POINTS = 25;
    private static final int PHOTO_POINTS = 20;

    private final ReviewId id;
    private final UserId userId;
    private final EventId eventId;
    private final TicketId ticketId;
    private final AttendanceVerification attendanceVerification;
    private final int pointsAwarded;
    private final Instant createdAt;
    private ReviewContent content;
    private ReviewStatus status;
    private Instant updatedAt;

    private Review(ReviewId id, UserId userId, EventId eventId, TicketId ticketId, AttendanceVerification attendanceVerification,
                   ReviewContent content, int pointsAwarded, ReviewStatus status, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.userId = userId;
        this.eventId = eventId;
        this.ticketId = ticketId;
        this.attendanceVerification = attendanceVerification;
        this.content = content;
        this.pointsAwarded = pointsAwarded;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /** Una reseña nueva, que se publica al momento. Escribir un comentario o poner una foto da más puntos. */
    public static Review create(UserId userId, EventId eventId, TicketId ticketId, AttendanceVerification attendanceVerification,
                                ReviewContent content) {
        int points = BASE_POINTS + (content.comment().isEmpty() ? 0 : COMMENT_POINTS) + (content.photoUrl() == null ? 0 : PHOTO_POINTS);
        Instant now = Instant.now();
        return new Review(ReviewId.generate(), userId, eventId, ticketId, attendanceVerification, content, points,
                ReviewStatus.PUBLISHED, now, now);
    }

    /** Una reseña ya guardada. */
    public static Review reconstitute(ReviewId id, UserId userId, EventId eventId, TicketId ticketId,
                                      AttendanceVerification attendanceVerification, ReviewContent content, int pointsAwarded,
                                      ReviewStatus status, Instant createdAt, Instant updatedAt) {
        return new Review(id, userId, eventId, ticketId, attendanceVerification, content, pointsAwarded, status, createdAt, updatedAt);
    }

    /** Corrige la reseña. Los puntos no cambian: ya se dieron al enviarla. */
    public void update(ReviewContent content) {
        this.content = content;
        updatedAt = Instant.now();
    }

    /** La retira de las listas públicas; su autor la sigue viendo. */
    public void hide() {
        status = ReviewStatus.HIDDEN;
        updatedAt = Instant.now();
    }

    public boolean isPublished() {
        return status == ReviewStatus.PUBLISHED;
    }

    /** Si quien la escribe entró de verdad: solo esas cuentan en las medias del evento. */
    public boolean isVerified() {
        return attendanceVerification == AttendanceVerification.TICKET_VERIFIED;
    }

    public ReviewId getId()                                   { return id; }
    public UserId getUserId()                                 { return userId; }
    public EventId getEventId()                               { return eventId; }
    public TicketId getTicketId()                             { return ticketId; }
    public AttendanceVerification getAttendanceVerification() { return attendanceVerification; }
    public ReviewContent getContent()                         { return content; }
    public int getPointsAwarded()                             { return pointsAwarded; }
    public ReviewStatus getStatus()                           { return status; }
    public Instant getCreatedAt()                             { return createdAt; }
    public Instant getUpdatedAt()                             { return updatedAt; }
}
