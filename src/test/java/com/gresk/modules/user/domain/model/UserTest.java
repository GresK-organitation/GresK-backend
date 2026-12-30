package com.gresk.modules.user.domain.model;

import com.gresk.modules.user.domain.exception.InvalidPointsException;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.id.AccountId;
import com.gresk.shared.domain.valueobject.AssetId;
import com.gresk.shared.domain.valueobject.City;
import com.gresk.shared.domain.valueobject.Description;
import com.gresk.shared.domain.valueobject.Email;
import com.gresk.shared.domain.valueobject.Name;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserTest {

    private final AccountId account = AccountId.generate();
    private final User user = User.create(account, Email.of("fan@example.com"), Name.of("Laura"), Description.of("Hola"),
            City.of("Barcelona"), AssetId.of(null), Set.of(MusicGenre.ROCK));

    @Test
    void nuevoComparteIdConSuCuentaYEmpiezaDeCero() {
        assertThat(user.getId().value()).isEqualTo(account.value());
        assertThat(user.getLoyaltyPoints()).isZero();
        assertThat(user.getTier()).isEqualTo(UserTier.FREE);
    }

    @Test
    @DisplayName("Sube a PREMIUM justo al llegar a 500 puntos")
    void nivel() {
        user.addPoints(499);
        assertThat(user.getTier()).isEqualTo(UserTier.FREE);
        user.addPoints(1);
        assertThat(user.getTier()).isEqualTo(UserTier.PREMIUM);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -5})
    void losPuntosSoloSeSuman(int points) {
        assertThatThrownBy(() -> user.addPoints(points)).isInstanceOf(InvalidPointsException.class);
    }

    @Test
    void editarElPerfilSustituyeLosGenerosYNoTocaLosPuntosNiLaFoto() {
        user.addPoints(50);
        user.updateAvatar(AssetId.of("foto"));

        user.updateProfile(Name.of("Marta"), Description.of(null), City.of("Girona"), Set.of(MusicGenre.JAZZ));

        assertThat(user.getName().value()).isEqualTo("Marta");
        assertThat(user.getCity().value()).isEqualTo("Girona");
        assertThat(user.getMusicGenres()).containsExactly(MusicGenre.JAZZ);
        assertThat(user.getLoyaltyPoints()).isEqualTo(50);
        assertThat(user.getAvatarAssetId().value()).isEqualTo("foto");
    }
}
