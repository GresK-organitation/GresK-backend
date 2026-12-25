package com.gresk.modules.artist.application.dto.profile;

import com.gresk.modules.artist.domain.model.profile.Artist;
import com.gresk.modules.artist.domain.model.profile.ArtistSummary;

/** Un artista de la cartera con su actividad. */
public record ArtistWithSummary(Artist artist, ArtistSummary summary) {}
