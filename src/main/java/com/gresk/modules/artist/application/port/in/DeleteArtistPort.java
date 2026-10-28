package com.gresk.modules.artist.application.port.in;

public interface DeleteArtistPort {
    void execute(String artistId, String promoterId);
}
