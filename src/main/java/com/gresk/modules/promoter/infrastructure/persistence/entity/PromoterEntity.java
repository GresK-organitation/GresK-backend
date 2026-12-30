package com.gresk.modules.promoter.infrastructure.persistence.entity;

import com.gresk.shared.domain.MusicGenre;
import jakarta.persistence.*;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "promoters")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class PromoterEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "account_id", nullable = false, unique = true)
    private UUID accountId;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 600)
    private String description;

    @Column(name = "logo_asset_id", length = 255)
    private String logoAssetId;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, length = 100)
    private String country;

    @Column(length = 255)
    private String street;

    @Column(length = 50)
    private String phone;

    @Column(length = 255)
    private String website;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "promoter_genres", joinColumns = @JoinColumn(name = "promoter_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "genre", length = 50)
    @Builder.Default
    private Set<MusicGenre> genres = new HashSet<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private Long version;

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    public void updateProfile(String name, String description,
                               String city, String country, String street,
                               Set<MusicGenre> genres) {
        this.name        = name;
        this.description = description;
        this.city        = city;
        this.country     = country;
        this.street      = street;
        this.genres      = new HashSet<>(genres);
    }

    public void updateLogo(String logoAssetId) {
        this.logoAssetId = logoAssetId;
    }
}
