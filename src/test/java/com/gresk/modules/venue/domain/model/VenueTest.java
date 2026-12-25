package com.gresk.modules.venue.domain.model;

import com.gresk.modules.venue.domain.exception.CapacityConfigurationNotFoundException;
import com.gresk.modules.venue.domain.exception.DuplicateCapacityConfigurationException;
import com.gresk.modules.venue.domain.exception.InvalidVenueDataException;
import com.gresk.modules.venue.domain.model.valueobject.CapacityConfiguration;
import com.gresk.modules.venue.domain.model.valueobject.CapacityLayout;
import com.gresk.modules.venue.domain.model.valueobject.CurfewPolicy;
import com.gresk.modules.venue.domain.model.valueobject.EvacuationPlan;
import com.gresk.modules.venue.domain.model.valueobject.LicenseType;
import com.gresk.modules.venue.domain.model.valueobject.LoadingDockSpec;
import com.gresk.modules.venue.domain.model.valueobject.MunicipalLicense;
import com.gresk.modules.venue.domain.model.valueobject.VerificationStatus;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Address;
import com.gresk.shared.domain.valueobject.AssetId;
import com.gresk.shared.domain.valueobject.City;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class VenueTest {

    private static final Address ADDRESS = new Address("Carrer Nou de la Rambla 113", City.of("Barcelona"), "España");
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 22);
    private static final LocalTime TEN = LocalTime.of(10, 0);

    private final PromoterId creator = PromoterId.generate();
    private final VenueEditor creatorEditor = new VenueEditor(creator.value(), false);
    private final VenueEditor otherPromoter = new VenueEditor(UUID.randomUUID(), false);
    private final VenueEditor admin = new VenueEditor(UUID.randomUUID(), true);
    private final Venue venue = Venue.propose(creator, "Sala", ADDRESS, null, null);

    @Test
    void propuesta_quedaPendienteYLaEditanQuienLaPropusoYElEquipo() {
        assertThat(venue.getVerificationStatus()).isEqualTo(VerificationStatus.PENDING_VERIFICATION);
        assertThat(venue.canBeEditedBy(creatorEditor)).isTrue();
        assertThat(venue.canBeEditedBy(otherPromoter)).isFalse();
        assertThat(venue.canBeEditedBy(admin)).isTrue();
    }

    @Test
    void verificada_soloLaEditaElEquipo() {
        venue.verify(admin.id());

        assertThat(venue.isVerified()).isTrue();
        assertThat(venue.getVerifiedBy()).isEqualTo(admin.id().toString());
        assertThat(venue.getVerifiedAt()).isNotNull();
        assertThat(venue.canBeEditedBy(creatorEditor)).isFalse();
        assertThat(venue.canBeEditedBy(admin)).isTrue();
    }

    @Test
    void altaDelEquipo_naceVerificadaYSinPromotora() {
        Venue verified = Venue.registerVerified(admin.id(), "Sala", ADDRESS, null, null);

        assertThat(verified.isVerified()).isTrue();
        assertThat(verified.getCreatedByPromoterId()).isNull();
        assertThat(verified.canBeEditedBy(otherPromoter)).isFalse();
    }

    @Test
    void aforos_elCodigoEsUnicoYNoDistingueMayusculas() {
        venue.addCapacityConfiguration(capacity(" pista ", 900));

        assertThat(venue.requireCapacityConfiguration("Pista").maxCapacity()).isEqualTo(900);
        assertThatThrownBy(() -> venue.addCapacityConfiguration(capacity("PISTA", 100)))
                .isInstanceOf(DuplicateCapacityConfigurationException.class);
        assertThatThrownBy(() -> venue.requireCapacityConfiguration("GRADA"))
                .isInstanceOf(CapacityConfigurationNotFoundException.class);
    }

    @Test
    void licencias_unaPorTipo() {
        venue.registerLicense(license("1", LicenseType.NOISE_PERMIT));
        venue.registerLicense(license("2", LicenseType.SPECTACLE_PUBLIC));
        venue.registerLicense(license("3", LicenseType.SPECTACLE_PUBLIC));

        assertThat(venue.getLicenses()).extracting(MunicipalLicense::licenseNumber).containsExactly("1", "3");
    }

    @Test
    void licencia_valeDelPrimerDiaAlUltimoIncluidos() {
        MunicipalLicense license = license("1", LicenseType.OTHER);

        assertThat(license.isValidOn(TODAY)).isTrue();
        assertThat(license.isValidOn(TODAY.plusYears(1))).isTrue();
        assertThat(license.isValidOn(TODAY.minusDays(1))).isFalse();
        assertThat(license.isValidOn(TODAY.plusYears(1).plusDays(1))).isFalse();
    }

    @Test
    void sinDiasIndicados_laHoraLimiteNoTieneExcepciones() {
        assertThat(new CurfewPolicy(TEN, null, null, null).restrictedDays()).isEmpty();
    }

    @Test
    void losDatosQueNoPuedenSer_seRechazan() {
        List.<ThrowingCallable>of(
                () -> Venue.propose(creator, " ", ADDRESS, null, null),
                () -> new CapacityConfiguration("", "Pista", CapacityLayout.STANDING, 1),
                () -> new CapacityConfiguration("PISTA", "", CapacityLayout.STANDING, 1),
                () -> new CapacityConfiguration("PISTA", "Pista", null, 1),
                () -> capacity("PISTA", 0),
                () -> new CurfewPolicy(null, 90, null, null),
                () -> new EvacuationPlan(AssetId.of(""), 1, TODAY, null),
                () -> new EvacuationPlan(AssetId.of("plan"), 0, TODAY, null),
                () -> new EvacuationPlan(AssetId.of("plan"), 1, null, null),
                () -> new MunicipalLicense("", LicenseType.OTHER, "Ajuntament", TODAY, TODAY.plusDays(1)),
                () -> new MunicipalLicense("1", null, "Ajuntament", TODAY, TODAY.plusDays(1)),
                () -> new MunicipalLicense("1", LicenseType.OTHER, "", TODAY, TODAY.plusDays(1)),
                () -> new MunicipalLicense("1", LicenseType.OTHER, "Ajuntament", TODAY, TODAY),
                () -> new LoadingDockSpec(0, 1, 1, TEN, TEN.plusHours(1), 1, null),
                () -> new LoadingDockSpec(1, 1, 1, TEN, TEN, 1, null),
                () -> new LoadingDockSpec(1, 1, 1, TEN, TEN.plusHours(1), 0, null)
        ).forEach(invalid -> assertThatThrownBy(invalid).isInstanceOf(InvalidVenueDataException.class));
    }

    private static CapacityConfiguration capacity(String code, int max) {
        return new CapacityConfiguration(code, "Pista", CapacityLayout.STANDING, max);
    }

    private static MunicipalLicense license(String number, LicenseType type) {
        return new MunicipalLicense(number, type, "Ajuntament", TODAY, TODAY.plusYears(1));
    }
}
