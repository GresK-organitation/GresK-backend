package com.gresk.modules.tastemaker.domain.model;

import com.gresk.modules.tastemaker.domain.exception.InvalidTastemakerException;
import com.gresk.shared.domain.id.AccountId;

import java.time.Instant;
import java.util.Objects;

/**
 * Un creador (promotora, sello, periodista, artista local o medio) al que los fans siguen para ver lo que recomienda. Va unido a una
 * cuenta, porque es lo único que tienen en común un fan y una promotora.
 */
public final class TastemakerProfile {

    private static final int MAX_NAME_LENGTH = 150;
    private static final int MAX_BIO_LENGTH = 1000;

    private final TastemakerId id;
    private final AccountId accountId;
    private final TastemakerType type;
    private final String displayName;
    private final String bio;
    private final Instant createdAt;
    private final Instant verifiedAt;
    private TastemakerStatus status;
    private Instant updatedAt;

    private TastemakerProfile(TastemakerId id, AccountId accountId, TastemakerType type, String displayName, String bio, TastemakerStatus status,
                              Instant createdAt, Instant verifiedAt, Instant updatedAt) {
        this.id = Objects.requireNonNull(id);
        this.accountId = Objects.requireNonNull(accountId);
        this.type = Objects.requireNonNull(type);
        this.displayName = validName(displayName);
        this.bio = validBio(bio);
        this.status = Objects.requireNonNull(status);
        this.createdAt = Objects.requireNonNull(createdAt);
        this.verifiedAt = verifiedAt;
        this.updatedAt = Objects.requireNonNull(updatedAt);
    }

    public static TastemakerProfile invite(AccountId accountId, TastemakerType type, String displayName, String bio) {
        Instant now = Instant.now();
        return new TastemakerProfile(TastemakerId.generate(), accountId, type, displayName, bio, TastemakerStatus.VERIFIED, now, now, now);
    }

    public static TastemakerProfile reconstitute(TastemakerId id, AccountId accountId, TastemakerType type, String displayName, String bio,
                                                 TastemakerStatus status, Instant createdAt, Instant verifiedAt, Instant updatedAt) {
        return new TastemakerProfile(id, accountId, type, displayName, bio, status, createdAt, verifiedAt, updatedAt);
    }

    public void revoke() {
        if (!isActive()) throw new InvalidTastemakerException("El perfil ya está revocado");
        status = TastemakerStatus.REVOKED;
        updatedAt = Instant.now();
    }

    public boolean isActive() {
        return status == TastemakerStatus.VERIFIED;
    }

    public boolean belongsTo(AccountId account) {
        return accountId.equals(account);
    }

    private static String validName(String name) {
        if (name == null || name.isBlank()) throw new InvalidTastemakerException("El nombre a mostrar no puede estar vacío");
        if (name.length() > MAX_NAME_LENGTH) {
            throw new InvalidTastemakerException("El nombre a mostrar no puede superar " + MAX_NAME_LENGTH + " caracteres");
        }
        return name.strip();
    }

    private static String validBio(String bio) {
        if (bio == null || bio.isBlank()) return null;
        if (bio.length() > MAX_BIO_LENGTH) throw new InvalidTastemakerException("La bio no puede superar " + MAX_BIO_LENGTH + " caracteres");
        return bio.strip();
    }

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
