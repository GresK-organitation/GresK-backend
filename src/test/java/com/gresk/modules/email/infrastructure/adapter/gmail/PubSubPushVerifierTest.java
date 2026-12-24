package com.gresk.modules.email.infrastructure.adapter.gmail;

import com.google.auth.oauth2.TokenVerifier;
import com.gresk.shared.domain.exception.InvalidWebhookCredentialsException;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.Test;

import java.security.KeyPair;
import java.time.Instant;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** El JWT de Google, firmado aquí con una clave de prueba en lugar de la suya. */
class PubSubPushVerifierTest {

    private static final KeyPair GOOGLE_KEY = Jwts.SIG.RS256.keyPair().build();
    private static final String AUDIENCE = "https://api.example.com/gmail";
    private static final String ACCOUNT = "push@proyecto.iam.gserviceaccount.com";

    private final PubSubPushVerifier verifier = new PubSubPushVerifier(properties("token-compartido", AUDIENCE, ACCOUNT),
            TokenVerifier.newBuilder().setIssuer("https://accounts.google.com").setAudience(AUDIENCE)
                    .setPublicKey(GOOGLE_KEY.getPublic()).build());

    @Test
    void aceptaElTokenDeNuestraSuscripcion() {
        assertThatNoException().isThrownBy(() -> verifier.verify("Bearer " + token().compact(), null));
    }

    @Test
    void rechazaOtraAudienciaOtraCuentaOtraFirmaYLosCaducados() {
        assertRejected("Bearer " + token().audience().single("https://otra.example.com").compact());
        assertRejected("Bearer " + token().claim("email", "otra@proyecto.iam.gserviceaccount.com").compact());
        assertRejected("Bearer " + token().claim("email_verified", false).compact());
        assertRejected("Bearer " + token().issuer("https://otro.example.com").compact());
        assertRejected("Bearer " + token().signWith(Jwts.SIG.RS256.keyPair().build().getPrivate()).compact());
        assertRejected("Bearer " + token().expiration(Date.from(Instant.now().minusSeconds(3600))).compact());
        assertRejected("Bearer basura");
        assertRejected(null);
    }

    @Test
    void conAudienciaElTokenCompartidoYaNoVale() {
        assertThatThrownBy(() -> verifier.verify(null, "token-compartido")).isInstanceOf(InvalidWebhookCredentialsException.class);
    }

    @Test
    void sinNingunaCredencialConfiguradaSeRechazaTodo() {
        var open = new PubSubPushVerifier(properties("", "", ""));
        assertThatThrownBy(() -> open.verify(null, "")).isInstanceOf(InvalidWebhookCredentialsException.class);
        assertThatThrownBy(() -> open.verify(null, null)).isInstanceOf(InvalidWebhookCredentialsException.class);
    }

    @Test
    void unaAudienciaSinCuentaDeServicioNoArranca() {
        assertThatIllegalStateException().isThrownBy(new PubSubPushVerifier(properties("", AUDIENCE, ""))::checkConfiguration);
    }

    private void assertRejected(String authorization) {
        assertThatThrownBy(() -> verifier.verify(authorization, null)).isInstanceOf(InvalidWebhookCredentialsException.class);
    }

    private static JwtBuilder token() {
        return Jwts.builder().issuer("https://accounts.google.com").audience().single(AUDIENCE)
                .claim("email", ACCOUNT).claim("email_verified", true)
                .issuedAt(new Date()).expiration(Date.from(Instant.now().plusSeconds(600)))
                .signWith(GOOGLE_KEY.getPrivate());
    }

    private static GmailProperties properties(String sharedToken, String audience, String serviceAccount) {
        return new GmailProperties("", "", "", "", "", null, null, "", sharedToken, audience, serviceAccount);
    }
}
