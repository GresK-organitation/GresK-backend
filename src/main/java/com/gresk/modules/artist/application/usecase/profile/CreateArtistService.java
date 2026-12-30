package com.gresk.modules.artist.application.usecase.profile;

import com.gresk.modules.artist.application.command.profile.SaveArtistCommand;
import com.gresk.modules.artist.application.port.in.profile.CreateArtistUseCase;
import com.gresk.modules.artist.domain.model.profile.Artist;
import com.gresk.modules.artist.domain.port.out.profile.ArtistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Sin transacción mientras se sube la foto: primero se valida todo y se sube al final. */
@Service
@RequiredArgsConstructor
public class CreateArtistService implements CreateArtistUseCase {

    private final ArtistRepository artists;
    private final ArtistSheets sheets;

    @Override
    public Artist execute(SaveArtistCommand command) {
        Artist artist = sheets.create(command);
        sheets.requireNewContact(artist.getContact(), artist.getPromoterId());
        sheets.requireNewSpotify(artist.getSpotifyProfile(), artist.getPromoterId());
        return sheets.withPhoto(command.photo(), photo -> {
            photo.ifPresent(artist::changePhoto);
            return artists.save(artist);
        });
    }
}
