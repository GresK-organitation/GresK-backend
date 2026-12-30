package com.gresk.modules.event.application.dto;

import com.gresk.modules.artist.api.ArtistView;
import com.gresk.modules.event.domain.model.Event;

import java.util.List;

/** Un evento y los artistas de su cartel, en orden. Si un artista se ha borrado, no aparece. */
public record EventDetails(Event event, List<ArtistView> artists) {}
