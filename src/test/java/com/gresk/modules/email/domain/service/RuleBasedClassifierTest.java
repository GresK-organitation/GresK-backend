package com.gresk.modules.email.domain.service;

import com.gresk.modules.email.EmailFixtures;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.valueobject.ClassificationResult;
import com.gresk.modules.email.domain.model.valueobject.ClassificationSource;
import com.gresk.modules.email.domain.model.valueobject.EmailClassification;
import com.gresk.modules.email.domain.model.valueobject.EmailLink;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class RuleBasedClassifierTest {

    private static final double ENOUGH = 0.85;

    private final RuleBasedClassifier classifier = new RuleBasedClassifier();

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Rider técnico actualizado | Os adjunto el backline y los monitores.                | RIDER",
            "Condiciones               | Os confirmo que el pago del honorario será por banco.  | CACHE",
            "Propuesta                 | El caché sería de 1.800 EUR.                           | CACHE",
            "Llegada                   | A las seis en la puerta                                | HORARIO",
            "Para firmar               | Os paso el contrato                                    | CONTRATO",
            "LIQUIDACION FINAL         | Adjunto                                                | LIQUIDACION",
            "Factura 2026-014          | Pendiente de pago, vence el día 30.                    | FACTURA"})
    void reconoceLosTiposHabitualesConSeguridad(String subject, String body, EmailClassification expected) {
        ClassificationResult result = classifier.classify(EmailFixtures.received(subject, body));

        assertThat(result.classification()).isEqualTo(expected);
        assertThat(result.source()).isEqualTo(ClassificationSource.RULES);
        assertThat(result.meetsThreshold(ENOUGH)).isTrue();
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Novedades | Os enviaré la factura de la producción | FACTURA",
            "Novedades | Mañana os paso la liquidación          | LIQUIDACION"})
    void loQueSoloSaleEnElCuerpoLoTieneQueConfirmarOtraCapa(String subject, String body, EmailClassification expected) {
        ClassificationResult result = classifier.classify(EmailFixtures.received(subject, body));

        assertThat(result.classification()).isEqualTo(expected);
        assertThat(result.meetsThreshold(ENOUGH)).isFalse();
    }

    @Test
    void sinTextoValeElNombreDelFichero() {
        assertThat(classifier.classify(EmailFixtures.withFiles("(sin asunto)", "Liquidación_bar.xlsx")).classification()).isEqualTo(EmailClassification.LIQUIDACION);
    }

    @Test
    void siNoSabeQueEsNoSeLoInventa() {
        assertThat(classifier.classify(EmailFixtures.received("Hola", "Nos vemos pronto por Madrid")).confidence()).isZero();
        assertThat(classifier.classify(EmailFixtures.received(null, null)).confidence()).isZero();
    }

    @Test
    void unaConversacionYaAsignadaContinua() {
        EmailMessage email = EmailFixtures.received("Cualquiera", "Cualquiera");
        email.assignTo(EmailLink.toEvent(UUID.randomUUID()));

        assertThat(classifier.classify(email).classification()).isEqualTo(EmailClassification.CONTINUATION);
        assertThat(classifier.classify(email).confidence()).isEqualTo(1.0);
    }
}
