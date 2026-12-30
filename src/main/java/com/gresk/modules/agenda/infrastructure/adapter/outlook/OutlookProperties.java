package com.gresk.modules.agenda.infrastructure.adapter.outlook;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/** @param webhookUrl la dirección pública que recibe los avisos; vacía si el entorno no tiene */
@ConfigurationProperties(prefix = "gresk.agenda.outlook")
public record OutlookProperties(
        @DefaultValue("") String clientId,
        @DefaultValue("") String clientSecret,
        @DefaultValue("common") String tenantId,
        @DefaultValue("") String redirectUri,
        @DefaultValue("") String webhookUrl,
        @DefaultValue("") String graphUrl,
        @DefaultValue("") String loginUrl) {}
