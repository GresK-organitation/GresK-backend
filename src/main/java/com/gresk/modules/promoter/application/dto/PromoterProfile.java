package com.gresk.modules.promoter.application.dto;

import com.gresk.shared.domain.MusicGenre;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record PromoterProfile(UUID id, String name, String email, String street, String city, String country, String logoUrl,
                              String description, Set<MusicGenre> musicalGenres, Instant createdAt) {}
