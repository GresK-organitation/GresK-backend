package com.gresk.modules.logistics.application.usecase;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.logistics.domain.exception.TourNotFoundException;
import com.gresk.modules.logistics.domain.model.Tour;
import com.gresk.modules.logistics.domain.model.TourStatus;
import com.gresk.modules.logistics.domain.model.Trips;
import com.gresk.modules.logistics.domain.model.valueobject.EmergencyContact;
import com.gresk.modules.logistics.domain.model.valueobject.TourDetails;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.exception.NotFoundException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;

class TourServicesTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID OTHER = UUID.randomUUID();
    private static final UUID ARTIST = UUID.randomUUID();

    private final InMemoryLogistics db = new InMemoryLogistics();
    private final ArtistApi artists = mock(ArtistApi.class);
    private final CreateTourService create = new CreateTourService(db.tours, artists);
    private final Tour tour = create.execute(PROMOTER, ARTIST, Trips.details(), List.of());
    private final UUID id = tour.getId().value();

    @Test
    void crear_exigeUnArtistaPropio() {
        doThrow(new NotFoundException("ARTIST_NOT_FOUND", "x")).when(artists).requireOwned(ARTIST, OTHER);
        assertThatThrownBy(() -> create.execute(OTHER, ARTIST, Trips.details(), List.of())).isInstanceOf(NotFoundException.class);
        assertThat(db.savedTours).hasSize(1);
    }

    @Test
    void leerYListar_soloLasPropias() {
        GetTourService get = new GetTourService(db.lookups);
        ListToursService list = new ListToursService(db.tours);
        assertThat(get.execute(id, PROMOTER)).isSameAs(tour);
        assertThatThrownBy(() -> get.execute(id, OTHER)).isInstanceOf(TourNotFoundException.class);
        assertThat(list.execute(PROMOTER, null, PageQuery.of(0, 20)).content()).containsExactly(tour);
        assertThat(list.execute(PROMOTER, TourStatus.ACTIVE, PageQuery.of(0, 20)).content()).isEmpty();
        assertThat(list.execute(OTHER, null, PageQuery.of(0, 20)).total()).isZero();
    }

    @Test
    void cambiar_datosFechasContactosYEstado() {
        new UpdateTourDetailsService(db.lookups, db.tours).execute(id, PROMOTER, new TourDetails("Otra", Trips.START, Trips.END, null));
        new UpdateTourLegsService(db.lookups, db.tours).execute(id, PROMOTER, List.of(Trips.leg(UUID.randomUUID(), 1, Trips.START)));
        new UpdateTourReferenceDataService(db.lookups, db.tours).execute(id, PROMOTER, List.of(new EmergencyContact("Ana", null, "600", null)), List.of());
        new ChangeTourStatusService(db.lookups, db.tours).execute(id, PROMOTER, TourStatus.ACTIVE, null);
        Tour saved = db.savedTours.get(tour.getId());
        assertThat(saved.getDetails().name()).isEqualTo("Otra");
        assertThat(saved.getLegs()).hasSize(1);
        assertThat(saved.getEmergencyContacts()).hasSize(1);
        assertThat(saved.getStatus()).isEqualTo(TourStatus.ACTIVE);
        assertThatThrownBy(() -> new ChangeTourStatusService(db.lookups, db.tours).execute(id, OTHER, TourStatus.CANCELLED, null))
                .isInstanceOf(TourNotFoundException.class);
    }
}
