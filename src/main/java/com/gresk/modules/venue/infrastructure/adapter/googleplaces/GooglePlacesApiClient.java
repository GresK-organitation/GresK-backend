package com.gresk.modules.venue.infrastructure.adapter.googleplaces;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "google-places-api", url = "${gresk.venue.google-places.api-url}")
public interface GooglePlacesApiClient {

    @PostMapping("/places:searchText")
    GooglePlacesDto.SearchResponse searchText(
            @RequestHeader("X-Goog-Api-Key") String apiKey,
            @RequestHeader("X-Goog-FieldMask") String fields,
            @RequestBody GooglePlacesDto.SearchRequest request);
}
