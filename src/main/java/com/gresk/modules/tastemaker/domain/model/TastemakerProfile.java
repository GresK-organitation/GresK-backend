package com.gresk.modules.tastemaker.domain.model;

import com.gresk.modules.account.domain.model.AccountId;
import com.gresk.modules.tastemaker.domain.exception.InvalidTastemakerException;

import java.time.Instant;
import java.util.Objects;

/**
 * Un creador de gusto (promotor, sello, periodista o artista local) al que
 * los usuarios pueden seguir para ver sus recomendaciones.
 * <p>
 * Se ancla a {@link AccountId} — no a un {@code userId}/{@code promoterId}
 * de un módulo concreto — porque es el único identificador común a las
 * cuatro variantes: un promotor y un usuario normal tienen cada uno su
 * propia identidad de dominio, pero ambos comparten la misma cuenta que
 * autentica el JWT. Para tastemakers de tipo LABEL/JOURNALIST/MEDIA_OUTLET
 * no existe ninguna tabla que reutilizar, así que este perfil es la única
 * fuente de verdad de "quién es este creador".
 */
public final class TastemakerProfile {

    private static final int MAX_DISPLAY_NAME_LENGTH = 150;
    private static final int MAX_BIO_LENGTH = 1000;

    private final TastemakerId id;
    private final AccountId accountId;
    private final TastemakerType type;
    private String displayName;
    private String bio;
    private TastemakerStatus status;
    private final Instant createdAt;
    private final Instant verifiedAt;
    private Instant updatedAt;

    private TastemakerProfile(TastemakerId id, AccountId accountId, TastemakerType type,
                               String displayName, String bio, TastemakerStatus status,
                               Instant createdAt, Instant verifiedAt, Instant updatedAt) {
        this.id = Objects.requireNonNull(id, "TastemakerId is required");
        this.accountId = Objects.requireNonNull(accountId, "AccountId is required");
        this.type = Objects.requireNonNull(type, "TastemakerType is required");
        this.status = Objects.requireNonNull(status, "TastemakerStatus is required");
        this.createdAt = Objects.requireNonNull(createdAt, "CreatedAt is required");
        this.verifiedAt = verifiedAt;
        this.updatedAt = Objects.requireNonNull(updatedAt, "UpdatedAt is required");
        this.displayName = validateDisplayName(displayName);
        this.bio = validateBio(bio);
    }

    /**
     * Alta directa por un admin, ya verificada — la cohorte de v1 es cerrada
     * por invitación, no hay flujo de auto-registro que deje un perfil en
     * un estado intermedio.
     */
    public static TastemakerProfile invite(AccountId accountId, TastemakerType type,
                                            String displayName, String bio) {
        Instant now = Instant.now();
        return new TastemakerProfile(TastemakerId.generate(), accountId, type,
                displayName, bio, TastemakerStatus.VERIFIED, now, now, now);
    }

    public static TastemakerProfile reconstitute(TastemakerId id, AccountId accountId, TastemakerType type,
                                                  String displayName, String bio, TastemakerStatus status,
                                                  Instant createdAt, Instant verifiedAt, Instant updatedAt) {
        return new TastemakerProfile(id, accountId, type, displayName, bio, status, createdAt, verifiedAt, updatedAt);
    }

    // ── Behaviours ────────────────────────────────────────────────────────────

    public void updateProfile(String newDisplayName, String newBio) {
        this.displayName = validateDisplayName(newDisplayName);
        this.bio = validateBio(newBio);
        this.updatedAt = Instant.now();
    }

    public void revoke() {
        if (status == TastemakerStatus.REVOKED) {
            throw new InvalidTastemakerException("El perfil ya está revocado");
        }
        this.status = TastemakerStatus.REVOKED;
        this.updatedAt = Instant.now();
    }

    public void reinstate() {
        if (status != TastemakerStatus.REVOKED) {
            throw new InvalidTastemakerException("Solo se puede reinstaurar un perfil revocado");
        }
        this.status = TastemakerStatus.VERIFIED;
        this.updatedAt = Instant.now();
    }

    public boolean isActive() {
        return status == TastemakerStatus.VERIFIED;
    }

    // ── Validation ────────────────────────────────────────────────────────────

    private static String validateDisplayName(String displayName) {
        if (displayName == null || displayName.isBlank()) {
            throw new InvalidTastemakerException("El nombre a mostrar no puede estar vacío");
        }
        if (displayName.length() > MAX_DISPLAY_NAME_LENGTH) {
            throw new InvalidTastemakerException(
                    "El nombre a mostrar no puede superar " + MAX_DISPLAY_NAME_LENGTH + " caracteres");
        }
        return displayName.strip();
    }

    private static String validateBio(String bio) {
        if (bio != null && bio.length() > MAX_BIO_LENGTH) {
            throw new InvalidTastemakerException("La bio no puede superar " + MAX_BIO_LENGTH + " caracteres");
        }
        return (bio == null || bio.isBlank()) ? null : bio.strip();
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public TastemakerId getId() { return id; }
    public AccountId getAccountId() { return accountId; }
    public TastemakerType getType() { return type; }
    public String getDisplayName() { return displayName; }
    public String getBio() { return bio; }
    public TastemakerStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getVerifiedAt() { return verifiedAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
