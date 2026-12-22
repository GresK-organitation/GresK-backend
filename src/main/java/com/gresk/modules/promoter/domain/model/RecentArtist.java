package com.gresk.modules.promoter.domain.model;

import java.util.UUID;

/** Un artista que la promotora ya ha programado. */
public record RecentArtist(UUID id, String name, String imageUrl) {}
