package com.gresk.modules.artist.application.usecase.profile;

import com.gresk.modules.artist.application.command.profile.SaveArtistCommand;
import com.gresk.modules.artist.application.port.in.profile.UpdateArtistUseCase;
import com.gresk.modules.artist.domain.model.profile.Artist;
import com.gresk.modules.artist.domain.model.profile.ArtistContact;
import com.gresk.modules.artist.domain.model.profile.SpotifyProfile;
import com.gresk.modules.artist.domain.port.out.profile.ArtistRepository;
import com.gresk.shared.domain.valueobject.AssetId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionOperations;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Sin transacción mientras se sube la foto. Los cambios se guardan con el artista bloqueado, para no pisar su nota ni sus conciertos. */
@Service
@RequiredArgsConstructor
public class UpdateArtistService implements UpdateArtistUseCase {

    private final OwnedArtists ownedArtists;
    private final ArtistRepository artists;
    private final ArtistSheets sheets;
    private final TransactionOperations transaction;

    @Override
    public Artist execute(UUID artistId, SaveArtistCommand command) {
        edited(ownedArtists.find(artistId, command.promoterId()), command);   // valida antes de subir nada
        return sheets.withPhoto(command.photo(), photo -> transaction.execute(status -> save(artistId, command, photo)));
    }

    private Artist save(UUID artistId, SaveArtistCommand command, Optional<AssetId> photo) {
        Artist artist = edited(ownedArtists.findForUpdate(artistId, command.promoterId()), command);
        photo.ifPresent(artist::changePhoto);
        return artists.save(artist);
    }

    private Artist edited(Artist artist, SaveArtistCommand command) {
        ArtistContact contact = artist.getContact();
        SpotifyProfile spotify = artist.getSpotifyProfile();
        sheets.apply(command, artist);
        if (!artist.getContact().equals(contact)) sheets.requireNewContact(artist.getContact(), artist.getPromoterId());
        if (!Objects.equals(artist.getSpotifyProfile().artistId(), spotify.artistId())) {
            sheets.requireNewSpotify(artist.getSpotifyProfile(), artist.getPromoterId());
        }
        return artist;
    }
}
