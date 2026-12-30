package com.gresk.modules.venue.infrastructure.adapter.googleplaces;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gresk.modules.venue.domain.port.out.PlaceSearchPort.Place;
import feign.Request;
import feign.RetryableException;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class GooglePlaceSearchAdapterTest {

    private static final String RESPONSE = """
            {"places": [
              {"id": "p1", "displayName": {"text": "Sala"}, "formattedAddress": "Completa",
               "location": {"latitude": 41.37, "longitude": 2.17},
               "addressComponents": [
                 {"longText": "Carrer Nou", "types": ["route"]}, {"longText": "113", "types": ["street_number"]},
                 {"longText": "Barcelona", "types": ["locality", "political"]}, {"longText": "España", "types": ["country"]}]},
              {"id": "p2", "formattedAddress": "Plaça Major, Vic"}
            ]}""";

    private static GooglePlaceSearchAdapter adapter(GooglePlacesApiClient api, String key) {
        return new GooglePlaceSearchAdapter(new GooglePlacesClient(api, key));
    }

    @Test
    void traduceLosSitiosAunqueFaltenDatos() throws Exception {
        var response = new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
                .readValue(RESPONSE, GooglePlacesDto.SearchResponse.class);

        assertThat(adapter((key, fields, request) -> response, "key").search("sala")).containsExactly(
                new Place("p1", "Sala", "Carrer Nou 113", "Barcelona", "España", 41.37, 2.17),
                new Place("p2", null, "Plaça Major, Vic", null, null, null, null));
        assertThat(adapter((key, fields, request) -> new GooglePlacesDto.SearchResponse(null), "key").search("nada")).isEmpty();
    }

    @Test
    void sinClaveOSinTextoNoLlama_ySiFallaNoHaySugerencias() {
        GooglePlacesApiClient down = (key, fields, request) -> {
            throw new RetryableException(0, "timeout", Request.HttpMethod.POST, (Long) null,
                    Request.create(Request.HttpMethod.POST, "/", Map.of(), null, null, null));
        };
        GooglePlacesApiClient unused = (key, fields, request) -> {
            throw new AssertionError("No debería llamar");
        };

        assertThat(adapter(down, "key").search("sala")).isEmpty();
        assertThat(adapter(unused, "").search("sala")).isEmpty();
        assertThat(adapter(unused, "key").search(" ")).isEmpty();
    }
}
