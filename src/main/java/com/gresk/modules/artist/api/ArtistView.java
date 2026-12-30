package com.gresk.modules.artist.api;

import java.util.UUID;

/** @param imageAssetId {@code null} si no tiene foto */
public record ArtistView(UUID id, String name, String imageAssetId) {}
