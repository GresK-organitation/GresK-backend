package com.gresk.modules.promoter.infrastructure.web.dto;

import com.gresk.modules.promoter.application.dto.PromoterProfile;
import com.gresk.shared.domain.MusicGenre;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record PromoterResponse(UUID id, String name, String email, String street, String city, String country, String logoUrl,
                               String description, Set<MusicGenre> musicalGenres, Instant createdAt) {

    public static PromoterResponse from(PromoterProfile profile) {
        return new PromoterResponse(profile.id(), profile.name(), profile.email(), profile.street(), profile.city(),
                profile.country(), profile.logoUrl(), profile.description(), profile.musicalGenres(), profile.createdAt());
    }
}
