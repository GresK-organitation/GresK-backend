package com.gresk.modules.logistics.application.usecase;

import com.gresk.modules.artist.api.ArtistTeamApi;
import com.gresk.modules.artist.api.BandMemberView;
import com.gresk.modules.booking.api.BookingApi;
import com.gresk.modules.booking.api.BookingView;
import com.gresk.modules.logistics.domain.exception.TourNotFoundException;
import com.gresk.modules.logistics.domain.model.CrewMember;
import com.gresk.modules.logistics.domain.model.Itinerary;
import com.gresk.modules.logistics.domain.model.RoomingList;
import com.gresk.modules.logistics.domain.model.Tour;
import com.gresk.modules.logistics.domain.model.TourBook;
import com.gresk.modules.logistics.domain.model.TravelParty;
import com.gresk.modules.logistics.domain.model.Trips;
import com.gresk.modules.logistics.domain.model.valueobject.CrewProfile;
import com.gresk.modules.logistics.domain.model.valueobject.PersonRef;
import com.gresk.modules.logistics.domain.model.valueobject.PersonType;
import com.gresk.modules.logistics.domain.model.valueobject.TravelPartyMember;
import com.gresk.modules.logistics.domain.model.valueobject.TravelRole;
import com.gresk.modules.logistics.domain.port.out.TourBookPdfPort;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.IdentityDocument;
import com.gresk.shared.domain.valueobject.IdentityDocumentType;
import com.gresk.shared.domain.valueobject.Name;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TourBookServicesTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final LocalDate SHOW = LocalDate.of(2027, 3, 2);

    private final InMemoryLogistics db = new InMemoryLogistics();
    private final BookingApi bookings = mock(BookingApi.class);
    private final ArtistTeamApi teams = mock(ArtistTeamApi.class);
    private final GenerateTourBookService service = new GenerateTourBookService(db.lookups, db.travelParties, db.itineraries, db.roomingLists,
            db.crew, bookings, teams);
    private final UUID booked = UUID.randomUUID();
    private final Tour tour = db.tours.save(Trips.tour(PROMOTER, Trips.leg(booked, 1, SHOW), Trips.leg(UUID.randomUUID(), 2, SHOW.plusDays(5))));
    private final UUID id = tour.getId().value();

    @Test
    void sinNadaPreparado_usaLoEscritoEnLaGira() {
        TourBook book = service.execute(id, PROMOTER);
        assertThat(book.documentAlerts()).isEmpty();
        assertThat(book.days()).hasSize(2).first().isEqualTo(new TourBook.Day(SHOW, "Sala escrita", "Girona", List.of(), List.of(), null));
        assertThatThrownBy(() -> service.execute(id, UUID.randomUUID())).isInstanceOf(TourNotFoundException.class);
    }

    @Test
    void juntaReservaTrayectosYHotelDeCadaDia() {
        when(bookings.findAll(any(), eq(PROMOTER))).thenReturn(List.of(new BookingView(booked, "Apolo", "Barcelona", Instant.now(),
                List.of(new BookingView.DaySheetLine(LocalTime.NOON, "DOORS", "Puertas", null)))));
        TravelPartyMember ana = Trips.member("Ana");
        travel(ana);
        UUID gone = UUID.randomUUID();
        Itinerary itinerary = Itinerary.create(tour);
        itinerary.replaceSegments(List.of(Trips.trip(Instant.parse("2027-03-02T08:00:00Z"), null, ana.id(), gone)));
        db.itineraries.save(itinerary);
        db.roomingLists.save(RoomingList.create(tour, Trips.stay(), List.of()));

        TourBook book = service.execute(id, PROMOTER);
        TourBook.Day first = book.days().getFirst();
        assertThat(first.venueName()).isEqualTo("Apolo");
        assertThat(first.schedule()).containsExactly(new TourBook.ScheduleLine(LocalTime.NOON, "DOORS", "Puertas", null));
        assertThat(first.transport()).singleElement().satisfies(trip -> assertThat(trip.travelerNames()).containsExactlyInAnyOrder("Ana", gone.toString()));
        assertThat(first.hotel()).isEqualTo(Trips.stay());
        assertThat(book.days().getLast().transport()).isEmpty();
        assertThat(book.days().getLast().hotel()).isNull();
    }

    @Test
    void avisaDeLosDocumentosQueCaducanAntesDeAcabar_deMusicosYEquipo() {
        CrewProfile profile = new CrewProfile(Name.of("Leo"), "Chófer", null, null);
        CrewMember leo = CrewMember.create(PromoterId.of(PROMOTER), profile);
        leo.update(profile, List.of(passport(Trips.END), new IdentityDocument(IdentityDocumentType.NATIONAL_ID, "B", "España", null)));
        db.crew.save(leo);
        CrewMember foreign = CrewMember.create(PromoterId.of(UUID.randomUUID()), profile);
        foreign.update(profile, List.of(passport(Trips.START)));
        db.crew.save(foreign);
        UUID singer = UUID.randomUUID();
        when(teams.findBandMembers(Set.of(singer), PROMOTER)).thenReturn(List.of(new BandMemberView(singer, "Ana", "Voz",
                List.of(passport(Trips.START), new IdentityDocument(IdentityDocumentType.WORK_VISA, "V", "España", Trips.END.plusDays(1))))));
        travel(person("Ana Voz", PersonType.BAND_MEMBER, singer), person("Leo", PersonType.CREW, leo.getId().value()),
                person("Ajeno", PersonType.CREW, foreign.getId().value()));

        assertThat(service.execute(id, PROMOTER).documentAlerts()).containsExactlyInAnyOrder(
                new TourBook.DocumentAlert("Ana Voz", IdentityDocumentType.PASSPORT, Trips.START),
                new TourBook.DocumentAlert("Leo", IdentityDocumentType.PASSPORT, Trips.END));
    }

    @Test
    void pdf_pintaElLibroDeEsaGira() {
        byte[] pdf = {1};
        TourBookPdfPort port = mock(TourBookPdfPort.class);
        when(port.render(any())).thenReturn(pdf);
        assertThat(new GenerateTourBookPdfService(service, port).execute(id, PROMOTER)).isSameAs(pdf);
    }

    private void travel(TravelPartyMember... members) {
        TravelParty party = TravelParty.create(tour);
        party.replaceMembers(List.of(members));
        db.travelParties.save(party);
    }

    private static TravelPartyMember person(String name, PersonType type, UUID personId) {
        return new TravelPartyMember(null, new PersonRef(type, personId), name, TravelRole.OTHER, null, null, true);
    }

    private static IdentityDocument passport(LocalDate expiry) {
        return new IdentityDocument(IdentityDocumentType.PASSPORT, "A", "España", expiry);
    }
}
