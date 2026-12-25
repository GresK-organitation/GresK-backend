package com.gresk.modules.artist.application.usecase.profile;

import com.gresk.modules.artist.application.command.profile.CreateArtistCommand;
import com.gresk.modules.artist.application.port.in.profile.CreateArtistUseCase;
import com.gresk.modules.artist.domain.exception.profile.ArtistAlreadyExistsException;
import com.gresk.modules.artist.domain.exception.profile.SpotifyProfileAlreadyLinkedException;
import com.gresk.modules.artist.domain.model.profile.Artist;
import com.gresk.modules.artist.domain.model.profile.ArtistContact;
import com.gresk.modules.artist.domain.model.profile.ArtistFee;
import com.gresk.modules.artist.domain.model.profile.FollowerCount;
import com.gresk.modules.artist.domain.model.profile.SocialLinks;
import com.gresk.modules.artist.domain.model.profile.SpotifyProfile;
import com.gresk.modules.artist.domain.port.out.profile.ArtistRepository;
import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.port.out.ImageStoragePort;
import com.gresk.shared.domain.valueobject.City;
import com.gresk.shared.domain.valueobject.Description;
import com.gresk.shared.domain.valueobject.Name;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Set;

/** Sin transacción mientras se sube la foto: primero se valida todo y se sube al final. */
@Service
@RequiredArgsConstructor
public class CreateArtistService implements CreateArtistUseCase {

    private static final String PHOTOS = "artists/photos";

    private final ArtistRepository artists;
    private final ImageStoragePort images;

    @Override
    public Artist execute(CreateArtistCommand command) {
        Artist artist = newArtist(command);
        if (artists.existsByContactAndPromoterId(artist.getContact(), artist.getPromoterId())) throw new ArtistAlreadyExistsException();
        SpotifyProfile spotify = artist.getSpotifyProfile();
        if (spotify.isLinked() && artists.existsOnSpotify(spotify.artistId())) {
            throw new SpotifyProfileAlreadyLinkedException(spotify.artistId());
        }
        FileUpload photo = command.photo();
        if (photo == null || photo.isEmpty()) return artists.save(artist);
        return images.uploadThen(photo, PHOTOS, stored -> {
            artist.changePhoto(stored);
            return artists.save(artist);
        });
    }

    private static Artist newArtist(CreateArtistCommand command) {
        CreateArtistCommand.SpotifyLink spotify = command.spotify();
        return Artist.create(PromoterId.of(command.promoterId()), Name.of(command.name()), City.of(command.origin()),
                MusicGenre.parseAll(command.genres()), Description.of(command.bio()), command.status(), ArtistFee.of(command.fee()),
                FollowerCount.of(command.followers()), command.tags() == null ? Set.of() : command.tags(),
                ArtistContact.of(command.contact()), SocialLinks.of(command.instagramUrl(), command.spotifyUrl()),
                SpotifyProfile.of(spotify.artistId(), spotify.name(), spotify.imageUrl(), spotify.genres()));
    }
}
