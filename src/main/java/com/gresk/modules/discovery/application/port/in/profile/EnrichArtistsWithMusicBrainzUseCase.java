package com.gresk.modules.discovery.application.port.in.profile;

/** Busca en MusicBrainz el país, la ciudad y el año de los artistas que aún no los tienen. */
public interface EnrichArtistsWithMusicBrainzUseCase {

    void execute();
}
