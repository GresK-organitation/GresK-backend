package com.gresk.modules.artist.application.port.in.profile;

public interface DeleteArtistUseCase {
    void execute(String artistId, String promoterId);
}
