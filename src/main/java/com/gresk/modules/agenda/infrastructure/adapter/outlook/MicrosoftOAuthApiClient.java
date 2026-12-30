package com.gresk.modules.agenda.infrastructure.adapter.outlook;

import com.gresk.modules.agenda.infrastructure.adapter.OAuthTokenResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "microsoft-oauth", url = "${gresk.agenda.outlook.login-url}")
interface MicrosoftOAuthApiClient {

    @PostMapping(value = "/{tenant}/oauth2/v2.0/token", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    OAuthTokenResponse token(@PathVariable("tenant") String tenant, @RequestBody Map<String, ?> form);
}
