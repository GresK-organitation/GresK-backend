package com.gresk.modules.agenda.infrastructure.adapter.google;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/** @param webhookUrl la dirección pública que recibe los avisos; vacía si el entorno no tiene */
@ConfigurationProperties(prefix = "gresk.agenda.google-calendar")
public record GoogleCalendarProperties(
        @DefaultValue("") String clientId,
        @DefaultValue("") String clientSecret,
        @DefaultValue("") String redirectUri,
        @DefaultValue("") String webhookUrl) {}
