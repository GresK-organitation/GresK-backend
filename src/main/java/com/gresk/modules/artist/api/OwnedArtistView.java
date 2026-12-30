package com.gresk.modules.artist.api;

import java.util.UUID;

/** @param origin de dónde es; {@code null} si no se ha indicado */
public record OwnedArtistView(UUID id, String name, String origin) {}
