package com.gresk.modules.artist.domain;

import com.gresk.shared.domain.exception.BusinessRuleException;
import com.gresk.modules.artist.domain.model.ArtistExploreProfile;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ArtistExploreProfileTest {

    @Test
    void unArtistaSinEditarEsVisible() {
        assertThat(ArtistExploreProfile.defaults().visible()).isTrue();
    }

    @Test
    void limpiaEspaciosVaciosYRepetidos() {
        var profile = new ArtistExploreProfile(true, "  Jerez ", List.of(" post-punk ", "", "post-punk"), null);

        assertThat(profile.city()).isEqualTo("Jerez");
        assertThat(profile.styleTags()).containsExactly("post-punk");
        assertThat(profile.soundsLike()).isEmpty();
    }

    @Test
    void rechazaMasEtiquetasDeLasPermitidas() {
        assertThatThrownBy(() -> new ArtistExploreProfile(true, null, List.of("a", "b", "c", "d"), List.of()))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void rechazaComasPorqueSeparanValores() {
        assertThatThrownBy(() -> new ArtistExploreProfile(true, null, List.of("rock, pop"), List.of()))
                .isInstanceOf(BusinessRuleException.class);
    }
}
