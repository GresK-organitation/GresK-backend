package com.gresk.modules.user.api;

import com.gresk.shared.domain.MusicGenre;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

/** Perfil resumido de un fan. */
public record UserView(UUID id, String name, String city, String avatarAssetId, Set<MusicGenre> genres, Instant createdAt) {}
