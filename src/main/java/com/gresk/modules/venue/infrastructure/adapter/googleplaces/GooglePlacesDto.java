package com.gresk.modules.venue.infrastructure.adapter.googleplaces;

import java.util.List;
import java.util.stream.Stream;

/** Lo que se usa de la Places API (New). Cualquier campo puede faltar. */
public final class GooglePlacesDto {

    private GooglePlacesDto() {}

    public record SearchRequest(String textQuery) {}

    public record SearchResponse(List<Place> places) {
        Stream<Place> stream() {
            return places == null ? Stream.empty() : places.stream();
        }
    }

    public record Place(String id, Text displayName, String formattedAddress, Location location, List<AddressComponent> addressComponents) {

        String name() {
            return displayName == null ? null : displayName.text();
        }

        /** Calle y número; si Google no los separa, la dirección completa. */
        String street() {
            String route = component("route");
            if (route == null) return formattedAddress;
            String number = component("street_number");
            return number == null ? route : route + " " + number;
        }

        String component(String type) {
            if (addressComponents == null) return null;
            return addressComponents.stream().filter(c -> c.types() != null && c.types().contains(type))
                    .map(AddressComponent::longText).findFirst().orElse(null);
        }
    }

    public record Text(String text) {}

    public record Location(Double latitude, Double longitude) {}

    public record AddressComponent(String longText, List<String> types) {}
}
