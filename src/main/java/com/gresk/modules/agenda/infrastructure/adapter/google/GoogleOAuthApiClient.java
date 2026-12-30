package com.gresk.modules.agenda.infrastructure.adapter.google;

import com.gresk.modules.agenda.infrastructure.adapter.OAuthTokenResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "google-oauth", url = "${gresk.agenda.google-calendar.oauth-url}")
interface GoogleOAuthApiClient {

    @PostMapping(value = "/token", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    OAuthTokenResponse token(@RequestBody Map<String, ?> form);

    /** El token va en el cuerpo: en la dirección acabaría en los registros. */
    @PostMapping(value = "/revoke", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    void revoke(@RequestBody Map<String, ?> form);
}
