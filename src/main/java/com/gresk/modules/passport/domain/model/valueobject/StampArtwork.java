package com.gresk.modules.passport.domain.model.valueobject;

import java.time.Instant;

/** Snapshot congelado en el momento del check-in: si el evento se edita después, el sello no cambia. */
public record StampArtwork(String posterAssetId, String eventTitle, String venueName, String venueCity, Instant eventDate) {}
