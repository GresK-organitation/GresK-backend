package com.gresk.modules.artist.domain.model.documents;

import com.gresk.modules.artist.domain.model.roster.BandMember;
import com.gresk.modules.artist.domain.model.roster.BandMemberId;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.IdentityDocument;
import com.gresk.shared.domain.valueobject.IdentityDocumentType;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/** Aviso a la promotora de que un documento de un músico va a caducar o ya ha caducado. */
public final class DocumentExpiryAlert {

    private final DocumentExpiryAlertId id;
    private final PromoterId            promoterId;
    private final ArtistId              artistId;
    private final BandMemberId          bandMemberId;
    private final IdentityDocumentType  documentType;
    private final LocalDate             expiryDate;
    private final String                message;
    private final Instant               createdAt;

    private boolean                     read;

    private DocumentExpiryAlert(DocumentExpiryAlertId id, PromoterId promoterId, ArtistId artistId, BandMemberId bandMemberId,
                                IdentityDocumentType documentType, LocalDate expiryDate, String message, boolean read,
                                Instant createdAt) {
        this.id           = Objects.requireNonNull(id);
        this.promoterId   = Objects.requireNonNull(promoterId);
        this.artistId     = Objects.requireNonNull(artistId);
        this.bandMemberId = Objects.requireNonNull(bandMemberId);
        this.documentType = Objects.requireNonNull(documentType);
        this.expiryDate   = Objects.requireNonNull(expiryDate);
        this.message      = Objects.requireNonNull(message);
        this.read         = read;
        this.createdAt    = Objects.requireNonNull(createdAt);
    }

    /** El texto no lleva el número del documento: el aviso también se manda por email. */
    public static DocumentExpiryAlert of(BandMember member, IdentityDocument document, LocalDate today) {
        return new DocumentExpiryAlert(DocumentExpiryAlertId.generate(), member.getPromoterId(), member.getArtistId(), member.getId(),
                document.type(), document.expiryDate(), message(member, document, today), false, Instant.now());
    }

    public static DocumentExpiryAlert reconstitute(DocumentExpiryAlertId id, PromoterId promoterId, ArtistId artistId,
                                                   BandMemberId bandMemberId, IdentityDocumentType documentType,
                                                   LocalDate expiryDate, String message, boolean read, Instant createdAt) {
        return new DocumentExpiryAlert(id, promoterId, artistId, bandMemberId, documentType, expiryDate, message, read, createdAt);
    }

    public void markRead() {
        read = true;
    }

    private static String message(BandMember member, IdentityDocument document, LocalDate today) {
        long days = ChronoUnit.DAYS.between(today, document.expiryDate());
        String when = days < 0 ? "caducó hace " + daysText(-days) : days == 0 ? "caduca hoy" : "caduca en " + daysText(days);
        return label(document.type()) + " de " + member.getName().value() + " " + when + ".";
    }

    private static String daysText(long days) {
        return days == 1 ? "1 día" : days + " días";
    }

    private static String label(IdentityDocumentType type) {
        return switch (type) {
            case NATIONAL_ID -> "El documento de identidad";
            case PASSPORT -> "El pasaporte";
            case WORK_VISA -> "El visado de trabajo";
            case RESIDENCE_PERMIT -> "El permiso de residencia";
        };
    }

    public DocumentExpiryAlertId getId()           { return id; }
    public PromoterId            getPromoterId()   { return promoterId; }
    public ArtistId              getArtistId()     { return artistId; }
    public BandMemberId          getBandMemberId() { return bandMemberId; }
    public IdentityDocumentType  getDocumentType() { return documentType; }
    public LocalDate             getExpiryDate()   { return expiryDate; }
    public String                getMessage()      { return message; }
    public boolean               isRead()          { return read; }
    public Instant               getCreatedAt()    { return createdAt; }
}
