package com.gresk.shared.domain.share;

import com.gresk.shared.domain.exception.BusinessRuleException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ShareLinksTest {

    private final InMemoryShareLinks repository = new InMemoryShareLinks();
    private final ShareLinks links = new ShareLinks(repository);
    private final Shareable document = new Shareable() {
        private String token;

        @Override
        public String getShareToken() {
            return token;
        }

        @Override
        public String generateShareToken() {
            if (token == null) token = UUID.randomUUID().toString();
            return token;
        }

        @Override
        public void revokeShareToken() {
            token = null;
        }
    };

    private Duration validity() {
        return Duration.between(Instant.now(), links.find(document).expiresAt());
    }

    @Test
    void unEnlaceNuevo_vale30Dias_yRenovarloSoloCambiaLoQueSeDice() {
        assertThat(links.find(document).token()).isNull();
        String token = links.open(document, null);
        assertThat(validity()).isBetween(Duration.ofDays(29), Duration.ofDays(30));

        assertThat(links.open(document, 7)).isEqualTo(token);
        assertThat(validity()).isBetween(Duration.ofDays(6), Duration.ofDays(7));
        links.open(document, null);
        assertThat(validity()).as("sin decir nada, sigue igual").isLessThan(Duration.ofDays(8));
        links.open(document, 0);
        assertThat(links.find(document).expiresAt()).isNull();
        assertThat(links.find(document).isExpired()).isFalse();
    }

    @Test
    void unEnlaceCaducado_noSeAbre_yAlCompartirDeNuevoEsOtro() {
        String token = links.open(document, 1);
        repository.expireAt(token, Instant.now().minusSeconds(1));
        assertThat(links.visit(document)).isFalse();
        assertThat(links.find(document).viewCount()).isZero();

        String renewed = links.open(document, null);
        assertThat(renewed).isNotEqualTo(token);
        assertThat(repository.find(token)).isEmpty();
        assertThat(links.visit(document)).isTrue();
    }

    @Test
    void lasVisitas_seCuentan_yRevocarloLasOlvida() {
        links.open(document, null);
        links.visit(document);
        links.visit(document);
        ShareLink link = links.find(document);
        assertThat(link.viewCount()).isEqualTo(2);
        assertThat(link.firstViewedAt()).isBeforeOrEqualTo(link.lastViewedAt());

        links.revoke(document);
        links.revoke(document);
        assertThat(document.getShareToken()).isNull();
        assertThat(repository.find(link.token())).isEmpty();
    }

    @Test
    void unEnlaceAnteriorAQueSeApuntaran_funcionaSinCaducidad() {
        document.generateShareToken();
        assertThat(links.find(document).expiresAt()).isNull();
        assertThat(links.visit(document)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 366})
    void laValidez_vaDe0A365Dias(int days) {
        assertThatThrownBy(() -> links.open(document, days)).isInstanceOf(BusinessRuleException.class).hasMessageContaining("365");
        assertThat(document.getShareToken()).isNull();
    }

    @Test
    void enviarUnDocumento_exigePdfOEnlace_yUnAsuntoDeUnaLinea() {
        assertThatThrownBy(() -> new DocumentDelivery("a@example.com", "Asunto", "Hola", false, false, null)).isInstanceOf(BusinessRuleException.class);
        assertThat(new DocumentDelivery("a@example.com", " Uno\r\nBcc: b@example.com", "Hola", true, false, null).subject())
                .isEqualTo("Uno Bcc: b@example.com");
    }
}
