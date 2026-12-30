package com.gresk.modules.promoter.domain.model;

import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.id.AccountId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Address;
import com.gresk.shared.domain.valueobject.AssetId;
import com.gresk.shared.domain.valueobject.CitySlug;
import com.gresk.shared.domain.valueobject.Description;
import com.gresk.shared.domain.valueobject.Email;
import com.gresk.shared.domain.valueobject.Name;
import lombok.Getter;

import java.time.Instant;
import java.util.Objects;
import java.util.Set;

/** El perfil profesional de una promotora. Comparte id con su cuenta. */
@Getter
public final class Promoter {

    private final PromoterId id;
    private final AccountId accountId;
    private final Email email;
    private final String phone;
    private final String website;
    private final Instant createdAt;
    private Name name;
    private Description description;
    private Address address;
    private AssetId logoAssetId;
    private Set<MusicGenre> musicalGenres;

    private Promoter(PromoterId id, AccountId accountId, AssetId logoAssetId, Email email, Name name, Address address,
                     Description description, Set<MusicGenre> musicalGenres, Instant createdAt, String phone, String website) {
        this.id = Objects.requireNonNull(id);
        this.accountId = Objects.requireNonNull(accountId);
        this.email = Objects.requireNonNull(email);
        this.createdAt = Objects.requireNonNull(createdAt);
        this.phone = phone;
        this.website = website;
        updateLogo(logoAssetId);
        updateProfile(name, address, description);
        replaceGenres(musicalGenres);
    }

    /** @param phone opcional, igual que {@code website} */
    public static Promoter create(AccountId accountId, Email email, Name name, Address address, Description description,
                                  AssetId logoAssetId, Set<MusicGenre> musicalGenres, String phone, String website) {
        return new Promoter(PromoterId.of(accountId.value()), accountId, logoAssetId, email, name, address, description,
                musicalGenres, Instant.now(), phone, website);
    }

    public static Promoter reconstitute(PromoterId id, AccountId accountId, AssetId logoAssetId, Email email, Name name,
                                        Address address, Description description, Set<MusicGenre> musicalGenres,
                                        Instant createdAt, String phone, String website) {
        return new Promoter(id, accountId, logoAssetId, email, name, address, description, musicalGenres, createdAt, phone, website);
    }

    public void updateProfile(Name name, Address address, Description description) {
        this.name = Objects.requireNonNull(name);
        this.address = Objects.requireNonNull(address);
        this.description = Objects.requireNonNull(description);
    }

    public void updateLogo(AssetId logoAssetId) {
        this.logoAssetId = Objects.requireNonNull(logoAssetId);
    }

    public void replaceGenres(Set<MusicGenre> genres) {
        this.musicalGenres = Set.copyOf(genres);
    }

    /** La clave con la que se agrupa la demanda de su ciudad. */
    public CitySlug citySlug() {
        return CitySlug.fromRaw(address.city().value());
    }
}
