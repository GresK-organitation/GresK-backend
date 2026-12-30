package com.gresk.modules.promoter.api;

import com.gresk.shared.domain.MusicGenre;

import java.util.Set;
import java.util.UUID;

/** Perfil resumido de una promotora. */
public record PromoterView(UUID id, String name, String email, String city, String country, String logoAssetId, Set<MusicGenre> genres) {}
