package com.gresk.modules.email.infrastructure.adapter.gmail;

import com.google.api.client.json.webtoken.JsonWebSignature;
import com.google.auth.oauth2.TokenVerifier;
import com.gresk.shared.domain.Secrets;
import com.gresk.shared.domain.exception.InvalidWebhookCredentialsException;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Comprueba que un aviso push viene de nuestra suscripción de Pub/Sub.
 *
 * <p>Con {@code pubsub-audience} se exige el JWT que firma Google en {@code Authorization}: firma, emisor, caducidad,
 * audiencia y cuenta de servicio. Sin ella, vale el token compartido de la URL. Sin ninguno de los dos se rechaza todo.
 */
@Slf4j
@Component
public class PubSubPushVerifier {

    private static final String GOOGLE = "https://accounts.google.com";
    private static final String BEARER = "Bearer ";

    private final GmailProperties properties;
    private final TokenVerifier googleTokens;

    @Autowired
    public PubSubPushVerifier(GmailProperties properties) {
        this(properties, TokenVerifier.newBuilder().setIssuer(GOOGLE).setAudience(properties.pubsubAudience()).build());
    }

    PubSubPushVerifier(GmailProperties properties, TokenVerifier googleTokens) {
        this.properties = properties;
        this.googleTokens = googleTokens;
    }

    /** Cualquiera puede pedir a Google un JWT con nuestra audiencia: sin la cuenta de servicio no probaría nada. */
    @PostConstruct
    void checkConfiguration() {
        if (requiresGoogleToken() && properties.pubsubServiceAccount().isBlank()) {
            throw new IllegalStateException("GMAIL_PUBSUB_AUDIENCE necesita también GMAIL_PUBSUB_SERVICE_ACCOUNT");
        }
    }

    /** @throws InvalidWebhookCredentialsException si no se puede acreditar que lo manda nuestra suscripción */
    public void verify(String authorization, String sharedToken) {
        boolean valid = requiresGoogleToken()
                ? isFromOurSubscription(authorization)
                : Secrets.matches(properties.pubsubVerificationToken(), sharedToken);
        if (!valid) {
            log.warn("Gmail webhook rejected: invalid credentials");
            throw new InvalidWebhookCredentialsException();
        }
    }

    private boolean requiresGoogleToken() {
        return !properties.pubsubAudience().isBlank();
    }

    private boolean isFromOurSubscription(String authorization) {
        if (authorization == null || !authorization.startsWith(BEARER)) return false;
        try {
            JsonWebSignature.Payload claims = googleTokens.verify(authorization.substring(BEARER.length())).getPayload();
            return properties.pubsubServiceAccount().equals(claims.get("email"))
                    && Boolean.TRUE.equals(claims.get("email_verified"));
        } catch (TokenVerifier.VerificationException | IllegalArgumentException e) {
            return false;
        }
    }
}
