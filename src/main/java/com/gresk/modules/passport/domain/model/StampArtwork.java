package com.gresk.modules.passport.domain.model;

import java.time.Instant;

/** Lo que se ve en el sello, tal como era el concierto al entrar: si después se edita, el sello no cambia. */
public record StampArtwork(String posterAssetId, String eventTitle, String venueName, String venueCity, Instant eventDate) {}
