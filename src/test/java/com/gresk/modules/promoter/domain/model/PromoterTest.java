package com.gresk.modules.promoter.domain.model;

import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.exception.ValidationException;
import com.gresk.shared.domain.id.AccountId;
import com.gresk.shared.domain.valueobject.Address;
import com.gresk.shared.domain.valueobject.AssetId;
import com.gresk.shared.domain.valueobject.City;
import com.gresk.shared.domain.valueobject.Description;
import com.gresk.shared.domain.valueobject.Email;
import com.gresk.shared.domain.valueobject.Name;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PromoterTest {

    private final AccountId account = AccountId.generate();
    private final Promoter promoter = Promoter.create(account, Email.of("sala@example.com"), Name.of("Sala"),
            new Address("Carrer Nou 1", City.of("L'Hospitalet"), "España"), Description.of(null), AssetId.of(null),
            Set.of(MusicGenre.ROCK), "600000000", null);

    @Test
    void nuevaComparteIdConSuCuenta() {
        assertThat(promoter.getId().value()).isEqualTo(account.value());
        assertThat(promoter.getLogoAssetId().isEmpty()).isTrue();
        assertThat(promoter.citySlug().value()).isEqualTo("l-hospitalet");
    }

    @Test
    void editarElPerfilNoTocaElEmailNiElTelefonoNiLosGeneros() {
        promoter.updateProfile(Name.of("Otra"), new Address("Plaça 2", City.of("Girona"), "España"), Description.of("Hola"));

        assertThat(promoter.getName().value()).isEqualTo("Otra");
        assertThat(promoter.getAddress().street()).isEqualTo("Plaça 2");
        assertThat(promoter.getEmail().value()).isEqualTo("sala@example.com");
        assertThat(promoter.getPhone()).isEqualTo("600000000");
        assertThat(promoter.getMusicalGenres()).containsExactly(MusicGenre.ROCK);
    }

    @Test
    void laDireccionNecesitaCalleYPais() {
        City city = City.of("Girona");
        assertThatThrownBy(() -> new Address(" ", city, "España")).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> new Address("Plaça 2", city, null)).isInstanceOf(ValidationException.class);
    }
}
