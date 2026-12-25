package com.gresk.modules.artist.application.usecase.profile;

import com.gresk.modules.artist.application.command.profile.SaveArtistCommand;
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
import com.gresk.shared.domain.valueobject.AssetId;
import com.gresk.shared.domain.valueobject.City;
import com.gresk.shared.domain.valueobject.Description;
import com.gresk.shared.domain.valueobject.Name;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

/** Lo común al alta y a la edición de una ficha: leer el formulario, comprobar que no se repite y subir la foto. */
@Component
@RequiredArgsConstructor
class ArtistSheets {

    private static final String PHOTOS = "artists/photos";

    private final ArtistRepository artists;
    private final ImageStoragePort images;

    Artist create(SaveArtistCommand command) {
        return Artist.create(PromoterId.of(command.promoterId()), Name.of(command.name()), City.of(command.origin()),
                MusicGenre.parseAll(command.genres()), Description.of(command.bio()), command.status(), ArtistFee.of(command.fee()),
                FollowerCount.of(command.followers()), tags(command), ArtistContact.of(command.contact()), links(command), spotify(command));
    }

    void apply(SaveArtistCommand command, Artist artist) {
        artist.edit(Name.of(command.name()), City.of(command.origin()), MusicGenre.parseAll(command.genres()), Description.of(command.bio()),
                command.status(), ArtistFee.of(command.fee()), FollowerCount.of(command.followers()), tags(command),
                ArtistContact.of(command.contact()), links(command), spotify(command));
    }

    /** Una promotora no puede tener dos artistas con el mismo contacto. */
    void requireNewContact(ArtistContact contact, PromoterId promoterId) {
        if (artists.existsByContactAndPromoterId(contact, promoterId)) throw new ArtistAlreadyExistsException();
    }

    /** Ni dos con el mismo perfil de Spotify. Otra promotora sí puede tenerlo. */
    void requireNewSpotify(SpotifyProfile spotify, PromoterId promoterId) {
        if (spotify.isLinked() && artists.existsOnSpotify(spotify.artistId(), promoterId)) {
            throw new SpotifyProfileAlreadyLinkedException(spotify.artistId());
        }
    }

    /** Sube la foto, si hay, y la borra si {@code save} falla. */
    Artist withPhoto(FileUpload photo, Function<Optional<AssetId>, Artist> save) {
        if (photo == null || photo.isEmpty()) return save.apply(Optional.empty());
        return images.uploadThen(photo, PHOTOS, stored -> save.apply(Optional.of(stored)));
    }

    private static Set<String> tags(SaveArtistCommand command) {
        return command.tags() == null ? Set.of() : command.tags();
    }

    private static SocialLinks links(SaveArtistCommand command) {
        return SocialLinks.of(command.instagramUrl(), command.spotifyUrl());
    }

    private static SpotifyProfile spotify(SaveArtistCommand command) {
        SaveArtistCommand.SpotifyLink spotify = command.spotify();
        return SpotifyProfile.of(spotify.artistId(), spotify.name(), spotify.imageUrl(), spotify.genres());
    }
}
