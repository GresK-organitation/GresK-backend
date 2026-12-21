package com.gresk.modules.ticket.infrastructure.config;

import com.gresk.modules.ticket.domain.port.out.PaymentGateway;
import com.gresk.modules.ticket.infrastructure.adapter.payment.FakePaymentGateway;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;

/** Elige la pasarela de pago según {@code gresk.payments.provider}. */
@Slf4j
@Configuration
public class PaymentConfiguration {

    @Bean
    PaymentGateway paymentGateway(@Value("${gresk.payments.provider}") String provider,
                                  @Value("${gresk.payments.allow-fake:false}") boolean allowFake,
                                  Environment environment) {
        if (!"fake".equals(provider)) {
            throw new IllegalStateException("Proveedor de pago desconocido en gresk.payments.provider: '"
                    + provider + "'. Valores admitidos: fake.");
        }
        if (environment.acceptsProfiles(Profiles.of("prod")) && !allowFake) {
            throw new IllegalStateException("El perfil prod no arranca con el pago simulado "
                    + "(gresk.payments.provider=fake), que regala las entradas. Configura una pasarela real o, "
                    + "si es una demo, define GRESK_PAYMENTS_ALLOW_FAKE=true.");
        }
        log.warn("Pago simulado activo: las compras se aprueban sin cobrar");
        return new FakePaymentGateway();
    }
}
