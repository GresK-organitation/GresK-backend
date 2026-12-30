package com.gresk.modules.artist.domain.model.profile;

import com.gresk.modules.artist.domain.exception.profile.InvalidArtistContactException;
import com.gresk.modules.artist.domain.exception.profile.InvalidArtistFeeException;
import com.gresk.modules.artist.domain.exception.profile.InvalidFollowerCountException;
import com.gresk.modules.artist.domain.exception.profile.InvalidSocialUrlException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ArtistValuesTest {

    @ParameterizedTest
    @ValueSource(strings = {"ftp://x.com/a", "javascript:alert(1)", "https://", "https:///ruta", "no es un enlace"})
    void enlace_rechazaLoQueNoEsUnaDireccionWeb(String url) {
        assertThatThrownBy(() -> SocialLinks.of(url, null)).isInstanceOf(InvalidSocialUrlException.class);
        assertThatThrownBy(() -> SocialLinks.of(null, url)).isInstanceOf(InvalidSocialUrlException.class);
    }

    @Test
    void enlace_vacioSiNoSeIndica() {
        assertThat(SocialLinks.of(" ", " https://open.spotify.com/a ")).isEqualTo(new SocialLinks("", "https://open.spotify.com/a"));
    }

    @Test
    void spotify_sinIdNoGuardaNadaMas() {
        assertThat(SpotifyProfile.of(" ", "Nombre", "foto", List.of("indie")))
                .isEqualTo(new SpotifyProfile(null, null, null, List.of())).returns(false, SpotifyProfile::isLinked);
    }

    @Test
    void textos_rechazanLoQueNoCabe() {
        assertThatThrownBy(() -> ArtistContact.of(" ")).isInstanceOf(InvalidArtistContactException.class);
        assertThatThrownBy(() -> ArtistContact.of("x".repeat(256))).isInstanceOf(InvalidArtistContactException.class);
        assertThatThrownBy(() -> FollowerCount.of("x".repeat(51))).isInstanceOf(InvalidFollowerCountException.class);
        assertThatThrownBy(() -> ArtistFee.of("x".repeat(101))).isInstanceOf(InvalidArtistFeeException.class);
        assertThat(FollowerCount.of(null).value()).isEmpty();
    }
}
