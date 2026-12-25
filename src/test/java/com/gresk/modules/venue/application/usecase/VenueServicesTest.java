package com.gresk.modules.venue.application.usecase;

import com.gresk.modules.venue.application.command.AddCapacityConfigurationCommand;
import com.gresk.modules.venue.application.command.RegisterVenueCommand;
import com.gresk.modules.venue.application.command.UpdateCurfewPolicyCommand;
import com.gresk.modules.venue.application.command.UpdateEvacuationPlanCommand;
import com.gresk.modules.venue.application.command.UpdateLoadingDockSpecCommand;
import com.gresk.modules.venue.application.command.UpdateMunicipalLicenseCommand;
import com.gresk.modules.venue.application.command.UpsertPromoterVenueProfileCommand;
import com.gresk.modules.venue.application.dto.VenueSearchResult;
import com.gresk.modules.venue.application.query.ListVenuesQuery;
import com.gresk.modules.venue.domain.exception.CapacityConfigurationNotFoundException;
import com.gresk.modules.venue.domain.exception.PromoterVenueProfileNotFoundException;
import com.gresk.modules.venue.domain.exception.VenueNotEditableException;
import com.gresk.modules.venue.domain.exception.VenueNotFoundException;
import com.gresk.modules.venue.domain.model.PromoterVenueProfile;
import com.gresk.modules.venue.domain.model.Venue;
import com.gresk.modules.venue.domain.model.VenueEditor;
import com.gresk.modules.venue.domain.model.valueobject.CapacityLayout;
import com.gresk.modules.venue.domain.model.valueobject.LicenseType;
import com.gresk.modules.venue.domain.model.valueobject.VerificationStatus;
import com.gresk.modules.venue.domain.port.out.PlaceSearchPort.Place;
import com.gresk.modules.venue.domain.port.out.PromoterVenueProfileRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.VenueId;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Los casos de uso con los puertos en memoria. */
class VenueServicesTest {

    private static final LocalTime TEN = LocalTime.of(10, 0);

    private final VenueEditor promoter = new VenueEditor(UUID.randomUUID(), false);
    private final VenueEditor stranger = new VenueEditor(UUID.randomUUID(), false);
    private final VenueEditor admin = new VenueEditor(UUID.randomUUID(), true);
    private final InMemoryVenues venues = new InMemoryVenues();
    private final InMemoryProfiles profiles = new InMemoryProfiles();

    private UUID register(VenueEditor who, String name, String placeId) {
        return new RegisterVenueService(venues)
                .execute(new RegisterVenueCommand(who, name, "Carrer 1", "Barcelona", "España", 41.37, 2.17, placeId)).getId().value();
    }

    private Venue get(UUID id) {
        return new GetVenueService(venues).execute(id);
    }

    // ── Alta y consulta ──────────────────────────────────────────────────────

    @Test
    void alta_dependeDeQuienLaHace() {
        assertThat(get(register(promoter, "Propuesta", null)).isVerified()).isFalse();
        assertThat(get(register(admin, "Del equipo", null)).isVerified()).isTrue();
    }

    @Test
    void alta_delMismoSitioDevuelveLaQueYaHay() {
        UUID first = register(promoter, "Sala", "place-1");

        assertThat(register(stranger, "Otro nombre", "place-1")).isEqualTo(first);
        assertThat(venues.count()).isEqualTo(1);
    }

    @Test
    void alta_sinLasDosCoordenadasNoGuardaNinguna() {
        Venue venue = new RegisterVenueService(venues)
                .execute(new RegisterVenueCommand(promoter, "Sala", "Carrer 1", "Barcelona", "España", 41.37, null, null));

        assertThat(venue.getCoordinates()).isNull();
    }

    @Test
    void lista_filtraPorEstado() {
        register(promoter, "Pendiente", null);
        register(admin, "Verificada", null);
        var service = new ListVenuesService(venues);

        assertThat(service.execute(new ListVenuesQuery("", null, PageQuery.of(0, 20))).total()).isEqualTo(2);
        assertThat(service.execute(new ListVenuesQuery("", VerificationStatus.PENDING_VERIFICATION, PageQuery.of(0, 20))).content())
                .extracting(Venue::getName).containsExactly("Pendiente");
    }

    @Test
    void buscador_primeroElCatalogoYSinRepetirSitios() {
        UUID known = register(admin, "Apolo", "place-1");
        register(admin, "Apolo a mano", null);
        var service = new SearchVenuesService(venues, text -> List.of(place("place-1"), place("place-2")));

        List<VenueSearchResult> results = service.execute("apolo");

        assertThat(results).extracting(VenueSearchResult::externalPlaceId).containsExactly("place-1", null, "place-2");
        assertThat(results).extracting(VenueSearchResult::alreadyInCatalog).containsExactly(true, true, false);
        assertThat(results.getFirst().existingVenueId()).isEqualTo(known);
        assertThat(results.getFirst().latitude()).isEqualTo(41.37);
    }

    // ── Ficha técnica ────────────────────────────────────────────────────────

    @Test
    void quienLaPropuso_completaLaFichaHastaQueSeVerifica() {
        UUID id = register(promoter, "Sala", null);

        new AddCapacityConfigurationService(venues)
                .execute(new AddCapacityConfigurationCommand(id, "PISTA", "Pista", CapacityLayout.STANDING, 900, promoter));
        new UpdateCurfewPolicyService(venues)
                .execute(new UpdateCurfewPolicyCommand(id, LocalTime.of(3, 0), 100, Set.of(DayOfWeek.SUNDAY), null, promoter));
        new UpdateLoadingDockSpecService(venues)
                .execute(new UpdateLoadingDockSpecCommand(id, 3.5, 2.5, 3500, TEN, TEN.plusHours(4), 1, null, promoter));

        assertThat(get(id).getCapacityConfigurations()).hasSize(1);
        assertThat(get(id).getCurfewPolicy().maxDecibels()).isEqualTo(100);
        assertThat(get(id).getLoadingDockSpec().dockCount()).isEqualTo(1);

        new VerifyVenueService(venues).execute(id, admin.id());
        assertThatThrownBy(() -> new UpdateCurfewPolicyService(venues)
                .execute(new UpdateCurfewPolicyCommand(id, TEN, null, null, null, promoter))).isInstanceOf(VenueNotEditableException.class);
    }

    @Test
    void otraPromotora_noEditaLaFicha() {
        UUID id = register(promoter, "Sala", null);

        assertThatThrownBy(() -> new AddCapacityConfigurationService(venues)
                .execute(new AddCapacityConfigurationCommand(id, "PISTA", "Pista", CapacityLayout.STANDING, 900, stranger)))
                .isInstanceOf(VenueNotEditableException.class);
        assertThat(get(id).getCapacityConfigurations()).isEmpty();
    }

    @Test
    void elEquipo_guardaEvacuacionYLicencia() {
        UUID id = register(admin, "Sala", null);
        LocalDate today = LocalDate.of(2026, 12, 22);

        new UpdateEvacuationPlanService(venues).execute(new UpdateEvacuationPlanCommand(id, "plan", 800, today, "Bombers"));
        new UpdateMunicipalLicenseService(venues).execute(new UpdateMunicipalLicenseCommand(
                id, "1", LicenseType.SPECTACLE_PUBLIC, "Ajuntament", today, today.plusYears(1)));

        assertThat(get(id).getEvacuationPlan().certifiedCapacity()).isEqualTo(800);
        assertThat(get(id).getLicenses()).hasSize(1);
    }

    // ── Notas de la promotora ────────────────────────────────────────────────

    @Test
    void notas_sonDeCadaPromotora() {
        UUID id = register(admin, "Sala", null);
        var get = new GetPromoterVenueProfileService(profiles);
        assertThatThrownBy(() -> get.execute(promoter.id(), id)).isInstanceOf(PromoterVenueProfileNotFoundException.class);

        saveNotes(id, "Primera");
        saveNotes(id, "Segunda");

        assertThat(get.execute(promoter.id(), id).getInternalNotes()).isEqualTo("Segunda");
        assertThat(profiles.saved).hasSize(1);
        assertThatThrownBy(() -> get.execute(stranger.id(), id)).isInstanceOf(PromoterVenueProfileNotFoundException.class);
    }

    @Test
    void notas_deUnaSalaQueNoExiste() {
        assertThatThrownBy(() -> saveNotes(UUID.randomUUID(), "x")).isInstanceOf(VenueNotFoundException.class);
    }

    private void saveNotes(UUID venueId, String notes) {
        new UpsertPromoterVenueProfileService(profiles, venues).execute(new UpsertPromoterVenueProfileCommand(
                promoter.id(), venueId, "Contacto", null, null, notes, null));
    }

    // ── API para otros módulos ───────────────────────────────────────────────

    @Test
    void api_daLaSalaYSusAforos() {
        var api = new VenueApiService(venues);
        UUID id = register(admin, "Sala", null);
        new AddCapacityConfigurationService(venues)
                .execute(new AddCapacityConfigurationCommand(id, "PISTA", "Pista", CapacityLayout.STANDING, 900, admin));

        assertThat(api.get(id).city()).isEqualTo("Barcelona");
        assertThat(api.get(id).verified()).isTrue();
        assertThat(api.getCapacity(id, "pista").maxCapacity()).isEqualTo(900);
        assertThatThrownBy(() -> api.getCapacity(id, "GRADA")).isInstanceOf(CapacityConfigurationNotFoundException.class);

        UUID missing = UUID.randomUUID();
        assertThat(api.find(missing)).isEmpty();
        assertThatThrownBy(() -> api.get(missing)).isInstanceOf(VenueNotFoundException.class);
        assertThatThrownBy(() -> api.getCapacity(missing, "PISTA")).isInstanceOf(VenueNotFoundException.class);
    }

    private static Place place(String id) {
        return new Place(id, "Sitio", "Carrer 1", "Barcelona", "España", null, null);
    }

    private static final class InMemoryProfiles implements PromoterVenueProfileRepository {

        private final List<PromoterVenueProfile> saved = new ArrayList<>();

        @Override
        public PromoterVenueProfile save(PromoterVenueProfile profile) {
            if (!saved.contains(profile)) saved.add(profile);
            return profile;
        }

        @Override
        public Optional<PromoterVenueProfile> findByPromoterAndVenue(PromoterId promoterId, VenueId venueId) {
            return saved.stream().filter(p -> p.getPromoterId().equals(promoterId) && p.getVenueId().equals(venueId)).findFirst();
        }
    }
}
