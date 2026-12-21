package com.gresk.modules.ticket;

import com.gresk.modules.ticket.domain.model.PaymentMode;
import com.gresk.modules.ticket.domain.port.out.PaymentGateway;
import com.gresk.modules.ticket.infrastructure.config.PaymentConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class PaymentConfigurationTest {

    private final ApplicationContextRunner app = new ApplicationContextRunner()
            .withUserConfiguration(PaymentConfiguration.class)
            .withPropertyValues("gresk.payments.provider=fake");

    @Test
    @DisplayName("Fuera de producción, el pago simulado funciona sin más configuración")
    void sinPerfilProd_arrancaConPagoSimulado() {
        app.run(context -> assertThat(context.getBean(PaymentGateway.class).mode()).isEqualTo(PaymentMode.SIMULATED));
    }

    @Test
    @DisplayName("En producción no arranca con el pago simulado y dice cómo resolverlo")
    void prodConFake_noArranca() {
        app.withPropertyValues("spring.profiles.active=prod").run(context ->
                assertThat(context).getFailure().rootCause().hasMessageContaining("GRESK_PAYMENTS_ALLOW_FAKE=true"));
    }

    @Test
    @DisplayName("En producción arranca si el pago simulado se permite a propósito")
    void prodConFakePermitido_arranca() {
        app.withPropertyValues("spring.profiles.active=prod", "gresk.payments.allow-fake=true")
                .run(context -> assertThat(context).hasSingleBean(PaymentGateway.class));
    }

    @Test
    @DisplayName("Un proveedor desconocido no arranca")
    void proveedorDesconocido_noArranca() {
        app.withPropertyValues("gresk.payments.provider=otro")
                .run(context -> assertThat(context).getFailure().rootCause().hasMessageContaining("otro"));
    }
}
