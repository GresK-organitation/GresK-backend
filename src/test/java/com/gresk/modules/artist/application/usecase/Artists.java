package com.gresk.modules.artist.application.usecase;

import com.gresk.modules.artist.domain.model.profile.Artist;
import com.gresk.modules.artist.domain.model.profile.ArtistContact;
import com.gresk.modules.artist.domain.model.profile.ArtistFee;
import com.gresk.modules.artist.domain.model.profile.ArtistStatus;
import com.gresk.modules.artist.domain.model.profile.FollowerCount;
import com.gresk.modules.artist.domain.model.profile.SocialLinks;
import com.gresk.modules.artist.domain.model.profile.SpotifyProfile;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.City;
import com.gresk.shared.domain.valueobject.Description;
import com.gresk.shared.domain.valueobject.Name;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Artistas de ejemplo. */
public final class Artists {

    private Artists() {}

    public static Artist of(UUID promoterId, String name) {
        return onSpotify(promoterId, name, null);
    }

    public static Artist onSpotify(UUID promoterId, String name, String spotifyArtistId) {
        return Artist.create(PromoterId.of(promoterId), Name.of(name), City.of("Girona"), Set.of(MusicGenre.INDIE), Description.of("Bio"),
                ArtistStatus.AVAILABLE, ArtistFee.of("800–1.200 €"), FollowerCount.of("12k"), Set.of("fiable"),
                ArtistContact.of(name + "@example.com"), SocialLinks.of(null, null),
                SpotifyProfile.of(spotifyArtistId, name, null, List.of("indie")));
    }
}
