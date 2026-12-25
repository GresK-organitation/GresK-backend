package com.gresk.modules.email.infrastructure.adapter.gmail;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;

/**
 * @param pubsubTopic             tema de Pub/Sub al que avisa Gmail ({@code projects/…/topics/…}). Sin él no hay avisos y el correo se lee cada cierto tiempo
 * @param pubsubVerificationToken token compartido que Google añade a la URL del aviso
 * @param pubsubAudience          audiencia de la suscripción. Si está, se exige el JWT que firma Google
 * @param pubsubServiceAccount    cuenta de servicio con la que la suscripción firma ese JWT
 */
@ConfigurationProperties(prefix = "gresk.email.gmail")
public record GmailProperties(
        @DefaultValue("") String clientId,
        @DefaultValue("") String clientSecret,
        @DefaultValue("") String redirectUri,
        @DefaultValue("https://gmail.googleapis.com/") String apiUrl,
        @DefaultValue("https://oauth2.googleapis.com/token") String tokenUrl,
        @DefaultValue("3s") Duration connectTimeout,
        @DefaultValue("20s") Duration readTimeout,
        @DefaultValue("") String pubsubTopic,
        @DefaultValue("") String pubsubVerificationToken,
        @DefaultValue("") String pubsubAudience,
        @DefaultValue("") String pubsubServiceAccount
) {}
