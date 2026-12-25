package com.gresk.modules.discovery.domain.model.profile;

/** Lo que sabe MusicBrainz de un artista. Todo menos el id puede faltar. */
public record MusicBrainzArtistInfo(String id, String country, String city, Integer beginYear) {}
