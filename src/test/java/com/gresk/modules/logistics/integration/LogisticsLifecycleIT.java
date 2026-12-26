package com.gresk.modules.logistics.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.gresk.modules.logistics.application.port.in.PurgeTravelNeedsUseCase;
import com.gresk.support.CommunityIntegrationTest;
import com.gresk.support.Concurrently;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static com.gresk.support.Callers.promoter;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

/** Una gira completa, del alta al libro de gira, por HTTP y contra PostgreSQL. */
class LogisticsLifecycleIT extends CommunityIntegrationTest {

    private static final String BASE = "/api/v1/logistics";
    private static final UUID OTHER = UUID.fromString("11111111-1111-1111-1111-111111111102");

    @Autowired private PurgeTravelNeedsUseCase purgeTravelNeeds;

    @Test
    @DisplayName("La gira guarda sus fechas en orden, sus contactos y sus sitios, y avanza por sus estados")
    void gira() throws Exception {
        UUID artist = artist("Gira");
        JsonNode created = expect(send(post(BASE + "/tours"), """
                {"artistId":"%s","name":" Gira norte ","startDate":"2027-03-01","endDate":"2027-03-10","notes":"Nota","legs":[%s,%s]}"""
                .formatted(artist, leg(booking(artist, "Dos"), 2, "2027-03-05"), leg(booking(artist, "Uno"), 1, "2027-03-02"))), 201);
        String url = BASE + "/tours/" + created.get("id").asText();
        assertThat(created.get("name").asText()).isEqualTo("Gira norte");
        assertThat(created.get("status").asText()).isEqualTo("PLANNED");
        assertThat(created.get("legs").findValuesAsText("sequenceOrder")).containsExactly("1", "2");

        expect(send(put(url), "{\"name\":\"Gira\",\"startDate\":\"2027-03-01\",\"endDate\":\"2027-03-12\",\"notes\":\"Nota\"}"), 200);
        expect(send(put(url + "/reference-data"), """
                {"emergencyContacts":[{"name":"Zoe","role":"Tour manager","phone":"600"},{"name":"Ana","phone":"601","notes":"Noches"}],
                 "pointsOfInterest":[{"name":"Bar","category":"RESTAURANT","address":"Calle 1","latitude":41.4,"longitude":2.1},
                                     {"name":"Farmacia","category":"PHARMACY"}]}"""), 200);
        JsonNode read = expect(mine(get(url)), 200);
        assertThat(read.get("endDate").asText()).isEqualTo("2027-03-12");
        assertThat(read.get("legs")).hasSize(2);
        assertThat(read.get("emergencyContacts").findValuesAsText("name")).containsExactly("Zoe", "Ana");
        assertThat(read.at("/pointsOfInterest/0/latitude").asDouble()).isEqualTo(41.4);
        assertThat(read.at("/pointsOfInterest/1/latitude").isNull()).isTrue();
        expect(send(put(url + "/legs"), "{\"legs\":[" + leg(booking(artist, "Tres"), 1, "2027-03-03") + "]}"), 200);
        assertThat(expect(mine(get(url)), 200).get("legs")).hasSize(1);

        assertThat(problem(send(patch(url + "/status"), "{\"targetStatus\":\"COMPLETED\"}"), 422)).isEqualTo("INVALID_TOUR");
        assertThat(expect(send(patch(url + "/status"), "{\"targetStatus\":\"ACTIVE\"}"), 200).get("status").asText()).isEqualTo("ACTIVE");
        JsonNode cancelled = expect(send(patch(url + "/status"), "{\"targetStatus\":\"CANCELLED\",\"reason\":\"Lluvia\"}"), 200);
        assertThat(cancelled.get("notes").asText()).isEqualTo("Nota | Lluvia");
        assertThat(problem(send(put(url), "{\"name\":\"x\",\"startDate\":\"2027-03-01\",\"endDate\":\"2027-03-12\"}"), 422)).isEqualTo("INVALID_TOUR");

        String id = created.get("id").asText();
        assertThat(expect(mine(get(BASE + "/tours")), 200).findValuesAsText("id")).contains(id);
        assertThat(expect(mine(get(BASE + "/tours?status=CANCELLED")), 200).findValuesAsText("id")).contains(id);
        assertThat(expect(mine(get(BASE + "/tours?status=ACTIVE")), 200).findValuesAsText("id")).doesNotContain(id);
        assertThat(problem(mine(get(BASE + "/tours/" + UUID.randomUUID())), 404)).isEqualTo("TOUR_NOT_FOUND");
    }

    @Test
    @DisplayName("El equipo guarda un documento de cada tipo y se puede dar de baja")
    void equipo() throws Exception {
        String id = crew("Marta");
        String url = BASE + "/crew-members/" + id;
        String body = "{\"name\":\"Marta Gil\",\"defaultRole\":\"Sonido\",\"contactPhone\":\"600\",\"documents\":[%s]}";
        expect(send(put(url), body.formatted(document("PASSPORT", "A1", "2027-01-01") + "," + document("NATIONAL_ID", "B1", "2030-01-01"))), 200);
        JsonNode renewed = expect(send(put(url), body.formatted(document("PASSPORT", "A2", "2032-01-01"))), 200);
        assertThat(renewed.get("name").asText()).isEqualTo("Marta Gil");
        assertThat(expect(mine(get(url)), 200).get("documents").findValuesAsText("documentNumber")).containsExactlyInAnyOrder("A2", "B1");

        assertThat(expect(mine(get(BASE + "/crew-members?activeOnly=true")), 200).findValuesAsText("id")).contains(id);
        assertThat(expect(mine(post(url + "/deactivate")), 200).get("active").asBoolean()).isFalse();
        assertThat(expect(mine(get(BASE + "/crew-members?activeOnly=true")), 200).findValuesAsText("id")).doesNotContain(id);
        assertThat(expect(mine(get(BASE + "/crew-members")), 200).findValuesAsText("id")).contains(id);
        assertThat(problem(mine(get(BASE + "/crew-members/" + UUID.randomUUID())), 404)).isEqualTo("CREW_MEMBER_NOT_FOUND");
    }

    @Test
    @DisplayName("El libro de gira reúne horarios, transporte, hotel y documentos que caducan")
    void libroDeGira() throws Exception {
        UUID artist = artist("Libro");
        UUID booking = booking(artist, "Apolo");
        jdbc.update("""
                INSERT INTO booking_day_sheet_entries (id, booking_id, entry_time, type, label, notes)
                VALUES (?, ?, '18:30', 'SOUNDCHECK', 'Prueba', 'Puntual')""", UUID.randomUUID(), booking);
        String tour = tour(artist, leg(booking, 1, "2027-03-02"));
        UUID singer = musician(artist, "Ana", "2027-02-01");
        String driver = crew("Leo");
        expect(send(put(BASE + "/crew-members/" + driver), "{\"name\":\"Leo Paz\",\"defaultRole\":\"Chófer\",\"documents\":["
                + document("PASSPORT", "C1", "2027-03-10") + "," + document("NATIONAL_ID", "C2", "2035-01-01") + "]}"), 200);

        assertThat(problem(mine(get(BASE + "/travel-parties/by-tour/" + tour)), 404)).isEqualTo("TRAVEL_PARTY_NOT_FOUND");
        String party = BASE + "/travel-parties/" + expect(send(post(BASE + "/travel-parties"), "{\"tourId\":\"" + tour + "\"}"), 201).get("id").asText();
        String singerMember = member(null, "BAND_MEMBER", singer.toString(), "Ana Voz", "MUSICIAN");
        String driverMember = member(null, "CREW", driver, "Leo", "DRIVER");
        assertThat(problem(send(put(party + "/members"), members(driverMember, driverMember)), 422)).isEqualTo("INVALID_TRAVEL_PARTY");
        JsonNode saved = expect(send(put(party + "/members"), members(singerMember, driverMember)), 200).get("members");
        assertThat(saved.findValuesAsText("displayName")).containsExactlyInAnyOrder("Ana Voz", "Leo");
        String ana = idOf(saved, "Ana Voz");
        String leo = idOf(saved, "Leo");
        JsonNode kept = expect(send(put(party + "/members"), members(member(ana, "BAND_MEMBER", singer.toString(), "Ana Voz", "MUSICIAN"),
                member(leo, "CREW", driver, "Leo", "DRIVER"))), 200).get("members");
        assertThat(idOf(kept, "Leo")).isEqualTo(leo);
        assertThat(kept.at("/0/needs/0/description").asText()).isEqualTo("Vegano");

        String itinerary = BASE + "/itineraries/" + expect(send(post(BASE + "/itineraries"), "{\"tourId\":\"" + tour + "\"}"), 201).get("id").asText();
        expect(send(put(itinerary + "/segments"), """
                {"segments":[{"type":"TRAIN","departureAt":"2027-03-02T15:00:00Z","departureLocation":"Girona","arrivalLocation":"Barcelona"},
                 {"type":"FLIGHT","departureAt":"2027-03-02T08:00:00Z","departureLocation":"Madrid","arrivalAt":"2027-03-02T09:00:00Z",
                  "arrivalLocation":"Girona","carrierOrOperator":"Iberia","segmentCode":"IB1","travelerIds":["%s"]}]}""".formatted(ana)), 200);
        assertThat(expect(mine(get(BASE + "/itineraries/by-tour/" + tour)), 200).get("segments").findValuesAsText("type"))
                .containsExactly("FLIGHT", "TRAIN");
        roomingList(tour, "[" + allotment("TWIN", 1) + "]");

        JsonNode book = expect(mine(get(BASE + "/tours/" + tour + "/tour-book")), 200);
        assertThat(book.get("tourName").asText()).isEqualTo("Gira");
        assertThat(book.at("/days/0/venueName").asText()).isEqualTo("Apolo");
        assertThat(book.at("/days/0/schedule/0/label").asText()).isEqualTo("Prueba");
        assertThat(book.at("/days/0/transport").findValuesAsText("type")).containsExactly("FLIGHT", "TRAIN");
        assertThat(book.at("/days/0/transport/0/travelerNames/0").asText()).isEqualTo("Ana Voz");
        assertThat(book.at("/days/0/hotel/hotelName").asText()).isEqualTo("Hotel");
        assertThat(book.get("documentAlerts").findValuesAsText("travelerName")).containsExactlyInAnyOrder("Ana Voz", "Leo");
        assertThat(book.get("documentAlerts").findValuesAsText("expiryDate")).containsExactlyInAnyOrder("2027-02-01", "2027-03-10");
        assertThat(statusOf(mine(get(BASE + "/tours/" + tour + "/tour-book/pdf"))).call()).isEqualTo(200);
    }

    @Test
    @DisplayName("Las habitaciones se reparten solas o a mano, sin pasar del cupo")
    void habitaciones() throws Exception {
        String tour = tour(artist("Hotel"), "");
        String party = BASE + "/travel-parties/" + expect(send(post(BASE + "/travel-parties"), "{\"tourId\":\"" + tour + "\"}"), 201).get("id").asText();
        JsonNode people = expect(send(put(party + "/members"), members(member(null, "CREW", crew("Uno Uno"), "Uno", "DRIVER"),
                member(null, "CREW", crew("Dos Dos"), "Dos", "MERCH"), member(null, "CREW", crew("Tres Tres"), "Tres", "OTHER"))), 200).get("members");
        String list = BASE + "/rooming-lists/" + roomingList(tour, "[" + allotment("DOUBLE", 1) + "]");
        assertThat(problem(mine(post(list + "/generate-assignments")), 422)).isEqualTo("INSUFFICIENT_ROOM_ALLOTMENT");

        String details = "{\"hotelName\":\"Hotel Mar\",\"checkInDate\":\"2027-03-01\",\"checkOutDate\":\"%s\",\"allotments\":[" + allotment("DOUBLE", 1) + ","
                + allotment("SINGLE", 1) + "]}";
        assertThat(problem(send(put(list), details.formatted("2027-03-01")), 422)).isEqualTo("INVALID_ROOMING_LIST");
        expect(send(put(list), details.formatted("2027-03-04")), 200);
        JsonNode shared = expect(mine(post(list + "/generate-assignments")), 200);
        assertThat(shared.get("hotelName").asText()).isEqualTo("Hotel Mar");
        assertThat(shared.get("assignments").findValuesAsText("roomType")).containsExactlyInAnyOrder("DOUBLE", "SINGLE");

        String uno = idOf(people, "Uno");
        String room = "{\"roomType\":\"SINGLE\",\"occupantIds\":[\"%s\"],\"roomNumber\":\"%s\"}";
        assertThat(problem(send(put(list + "/assignments"), "{\"assignments\":[" + room.formatted(uno, "1") + "," + room.formatted(idOf(people, "Dos"), "2") + "]}"),
                422)).isEqualTo("INVALID_ROOMING_LIST");
        expect(send(put(list + "/assignments"), "{\"assignments\":[" + room.formatted(uno, "101") + "]}"), 200);
        assertThat(expect(mine(get(list)), 200).at("/assignments/0/roomNumber").asText()).isEqualTo("101");
        assertThat(expect(mine(get(BASE + "/rooming-lists/by-tour/" + tour)), 200).findValuesAsText("hotelName")).containsExactly("Hotel Mar");
        String csv = mvc.perform(mine(get(list + "/export.csv"))).andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(csv).endsWith("SINGLE,\"101\",1,\"Uno\"\n");
        assertThat(problem(mine(get(BASE + "/rooming-lists/" + UUID.randomUUID())), 404)).isEqualTo("ROOMING_LIST_NOT_FOUND");
    }

    @Test
    @DisplayName("Las necesidades de los viajeros se borran a los 30 días de acabar la gira, y nada más")
    void necesidades() throws Exception {
        String tour = tour(artist("Salud"), "");
        String party = BASE + "/travel-parties/" + expect(send(post(BASE + "/travel-parties"), "{\"tourId\":\"" + tour + "\"}"), 201).get("id").asText();
        expect(send(put(party + "/members"), members(member(null, "CREW", crew("Eva Sol"), "Eva", "DRIVER"))), 200);
        LocalDate end = jdbc.queryForObject("SELECT end_date FROM tours WHERE id = ?::uuid", LocalDate.class, tour);

        purgeTravelNeeds.execute(end.plusDays(29));
        assertThat(expect(mine(get(BASE + "/travel-parties/by-tour/" + tour)), 200).at("/members/0/needs")).hasSize(1);

        purgeTravelNeeds.execute(end.plusDays(30));
        JsonNode members = expect(mine(get(BASE + "/travel-parties/by-tour/" + tour)), 200).get("members");
        assertThat(members.at("/0/needs")).isEmpty();
        assertThat(members.at("/0/displayName").asText()).isEqualTo("Eva");
    }

    @Test
    @DisplayName("Lo de otra promotora no existe: ni se lee, ni se cambia, ni se le cuelga nada")
    void ajeno() throws Exception {
        UUID artist = artist("Propia");
        String tour = tour(artist, "");
        String party = expect(send(post(BASE + "/travel-parties"), "{\"tourId\":\"" + tour + "\"}"), 201).get("id").asText();
        String itinerary = expect(send(post(BASE + "/itineraries"), "{\"tourId\":\"" + tour + "\"}"), 201).get("id").asText();
        String list = roomingList(tour, "[]");
        String crew = crew("Marta");
        String ofTour = "{\"tourId\":\"" + tour + "\"}";
        String stay = "\"hotelName\":\"H\",\"checkInDate\":\"2027-03-01\",\"checkOutDate\":\"2027-03-04\"}";
        Map<MockHttpServletRequestBuilder, String> requests = new LinkedHashMap<>();
        for (String path : List.of("/tours/" + tour, "/tours/" + tour + "/tour-book", "/tours/" + tour + "/tour-book/pdf",
                "/travel-parties/by-tour/" + tour, "/itineraries/by-tour/" + tour, "/rooming-lists/" + list, "/rooming-lists/by-tour/" + tour,
                "/rooming-lists/" + list + "/export.csv", "/crew-members/" + crew)) {
            requests.put(get(BASE + path), "");
        }
        requests.put(post(BASE + "/tours"), "{\"artistId\":\"" + artist + "\",\"name\":\"X\",\"startDate\":\"2027-03-01\",\"endDate\":\"2027-03-10\"}");
        requests.put(put(BASE + "/tours/" + tour), "{\"name\":\"X\",\"startDate\":\"2027-03-01\",\"endDate\":\"2027-03-10\"}");
        requests.put(put(BASE + "/tours/" + tour + "/legs"), "{\"legs\":[]}");
        requests.put(put(BASE + "/tours/" + tour + "/reference-data"), "{}");
        requests.put(patch(BASE + "/tours/" + tour + "/status"), "{\"targetStatus\":\"CANCELLED\"}");
        requests.put(post(BASE + "/travel-parties"), ofTour);
        requests.put(put(BASE + "/travel-parties/" + party + "/members"), "{\"members\":[]}");
        requests.put(post(BASE + "/itineraries"), ofTour);
        requests.put(put(BASE + "/itineraries/" + itinerary + "/segments"), "{\"segments\":[]}");
        requests.put(post(BASE + "/rooming-lists"), "{\"tourId\":\"" + tour + "\"," + stay);
        requests.put(put(BASE + "/rooming-lists/" + list), "{" + stay);
        requests.put(post(BASE + "/rooming-lists/" + list + "/generate-assignments"), "");
        requests.put(put(BASE + "/rooming-lists/" + list + "/assignments"), "{\"assignments\":[]}");
        requests.put(put(BASE + "/crew-members/" + crew), "{\"name\":\"Otra\",\"defaultRole\":\"X\"}");
        requests.put(post(BASE + "/crew-members/" + crew + "/deactivate"), "");
        for (Map.Entry<MockHttpServletRequestBuilder, String> request : requests.entrySet()) {
            int status = statusOf(request.getKey().with(promoter(OTHER)).contentType(MediaType.APPLICATION_JSON).content(request.getValue())).call();
            assertThat(status).as(request.getValue()).isEqualTo(404);
        }
        assertThat(expect(get(BASE + "/tours").with(promoter(OTHER)), 200).findValuesAsText("id")).doesNotContain(tour);
        assertThat(expect(get(BASE + "/crew-members").with(promoter(OTHER)), 200).findValuesAsText("id")).doesNotContain(crew);
        assertThat(expect(mine(get(BASE + "/tours/" + tour)), 200).get("status").asText()).isEqualTo("PLANNED");
    }

    @Test
    @DisplayName("Con el id de un miembro, un trayecto o una habitación de otra gira no se le puede quitar a nadie")
    void idsRobados() throws Exception {
        UUID artist = artist("Robo");
        String party = BASE + "/travel-parties/%s/members";
        String driver = crew("Leo");
        String victim = expect(send(post(BASE + "/travel-parties"), "{\"tourId\":\"" + tour(artist, "") + "\"}"), 201).get("id").asText();
        String thief = expect(send(post(BASE + "/travel-parties"), "{\"tourId\":\"" + tour(artist, "") + "\"}"), 201).get("id").asText();
        String stolen = expect(send(put(party.formatted(victim)), members(member(null, "CREW", driver, "Leo", "DRIVER"))), 200)
                .at("/members/0/id").asText();
        assertThat(problem(send(put(party.formatted(thief)), members(member(stolen, "CREW", driver, "Ladrón", "DRIVER"))), 409)).isEqualTo("DATA_CONFLICT");
        assertThat(jdbc.queryForObject("SELECT display_name FROM travel_party_members WHERE id = ?", String.class, UUID.fromString(stolen))).isEqualTo("Leo");
    }

    @Test
    @DisplayName("Los documentos de un músico de otra promotora no salen en el libro de gira")
    void documentosAjenos() throws Exception {
        UUID artist = artist("Ajeno");
        UUID singer = musician(artist, "Ana", "2027-02-01");
        jdbc.update("UPDATE band_member SET promoter_id = ? WHERE id = ?", OTHER, singer);
        String tour = tour(artist, "");
        String party = expect(send(post(BASE + "/travel-parties"), "{\"tourId\":\"" + tour + "\"}"), 201).get("id").asText();
        expect(send(put(BASE + "/travel-parties/" + party + "/members"), members(member(null, "BAND_MEMBER", singer.toString(), "Ana", "MUSICIAN"))), 200);
        assertThat(expect(mine(get(BASE + "/tours/" + tour + "/tour-book")), 200).get("documentAlerts")).isEmpty();
    }

    @Test
    @DisplayName("Cuatro altas a la vez dejan un solo grupo y un solo itinerario por gira")
    void altasALaVez() throws Exception {
        String tour = "{\"tourId\":\"" + tour(artist("Carrera"), "") + "\"}";
        for (String path : List.of("/travel-parties", "/itineraries")) {
            List<Callable<Integer>> creations = Stream.generate(() -> statusOf(send(post(BASE + path), tour))).limit(4).toList();
            assertThat(Concurrently.run(creations)).containsOnlyOnce(201).containsOnly(201, 409);
        }
        assertThat(problem(send(post(BASE + "/travel-parties"), tour), 409)).isEqualTo("TRAVEL_PARTY_ALREADY_EXISTS");
        assertThat(problem(send(post(BASE + "/itineraries"), tour), 409)).isEqualTo("ITINERARY_ALREADY_EXISTS");
    }

    @Test
    @DisplayName("Dos cambios sobre la misma versión: el segundo no pisa al primero")
    void versiones() throws Exception {
        String url = BASE + "/tours/" + tour(artist("Versión"), "");
        String body = "{\"name\":\"Gira %d\",\"startDate\":\"2027-03-01\",\"endDate\":\"2027-03-10\"}";
        List<Callable<Integer>> edits = IntStream.range(0, 6).mapToObj(i -> statusOf(send(put(url), body.formatted(i)))).toList();
        assertThat(Concurrently.run(edits)).contains(200).containsOnly(200, 409);
        long saved = jdbc.queryForObject("SELECT version FROM tours WHERE id = ?", Long.class, UUID.fromString(url.substring(url.lastIndexOf('/') + 1)));
        assertThat(saved).isPositive();
    }

    private String tour(UUID artist, String legs) throws Exception {
        return expect(send(post(BASE + "/tours"), "{\"artistId\":\"%s\",\"name\":\"Gira\",\"startDate\":\"2027-03-01\",\"endDate\":\"2027-03-10\",\"legs\":[%s]}"
                .formatted(artist, legs)), 201).get("id").asText();
    }

    private String crew(String name) throws Exception {
        return expect(send(post(BASE + "/crew-members"), "{\"name\":\"" + name + "\",\"defaultRole\":\"Técnico\"}"), 201).get("id").asText();
    }

    private String roomingList(String tour, String allotments) throws Exception {
        return expect(send(post(BASE + "/rooming-lists"),
                "{\"tourId\":\"%s\",\"hotelName\":\"Hotel\",\"checkInDate\":\"2027-03-01\",\"checkOutDate\":\"2027-03-04\",\"allotments\":%s}"
                        .formatted(tour, allotments)), 201).get("id").asText();
    }

    private UUID booking(UUID artist, String venue) {
        UUID id = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO bookings (id, promoter_id, artist_id, venue_name, venue_country, venue_city, event_date, day_sheet_show_date, status)
                VALUES (?, ?, ?, ?, 'España', 'Barcelona', '2027-03-02T20:00:00Z', '2027-03-02', 'CONFIRMED')""", id, PROMOTER, artist, venue);
        return id;
    }

    private UUID musician(UUID artist, String name, String expiry) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO band_member (id, artist_id, promoter_id, name, role_in_band) VALUES (?, ?, ?, ?, 'Voz')", id, artist, PROMOTER, name);
        jdbc.update("INSERT INTO band_member_document (band_member_id, doc_type, document_number, issuing_country, expiry_date) "
                + "VALUES (?, 'PASSPORT', 'P1', 'España', ?::date)", id, expiry);
        return id;
    }

    private static String leg(UUID booking, int order, String date) {
        return "{\"bookingId\":\"%s\",\"sequenceOrder\":%d,\"showDate\":\"%s\",\"venueName\":\"Sala\",\"venueCity\":\"Girona\"}".formatted(booking, order, date);
    }

    private static String document(String type, String number, String expiry) {
        return "{\"type\":\"%s\",\"documentNumber\":\"%s\",\"issuingCountry\":\"España\",\"expiryDate\":\"%s\"}".formatted(type, number, expiry);
    }

    private static String allotment(String type, int quantity) {
        return "{\"roomType\":\"%s\",\"quantity\":%d,\"costAmount\":80.50,\"currency\":\"EUR\"}".formatted(type, quantity);
    }

    private static String member(String id, String personType, String person, String name, String role) {
        return "{\"id\":%s,\"personType\":\"%s\",\"personId\":\"%s\",\"displayName\":\"%s\",\"role\":\"%s\",\"needs\":[{\"type\":\"DIETARY\",\"description\":\"Vegano\"}]}"
                .formatted(id == null ? "null" : "\"" + id + "\"", personType, person, name, role);
    }

    private static String members(String... members) {
        return "{\"members\":[" + String.join(",", members) + "]}";
    }

    private static String idOf(JsonNode members, String name) {
        for (JsonNode member : members) if (member.get("displayName").asText().equals(name)) return member.get("id").asText();
        throw new AssertionError("Sin " + name);
    }

    private String problem(MockHttpServletRequestBuilder request, int status) throws Exception {
        return expect(request, status).get("code").asText();
    }

    private static MockHttpServletRequestBuilder mine(MockHttpServletRequestBuilder request) {
        return request.with(promoter(PROMOTER));
    }

    private static MockHttpServletRequestBuilder send(MockHttpServletRequestBuilder request, String body) {
        return mine(request).contentType(MediaType.APPLICATION_JSON).content(body);
    }
}
