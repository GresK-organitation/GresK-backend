package com.gresk.modules.email.domain.model;

import com.gresk.modules.email.EmailFixtures;
import com.gresk.modules.email.domain.exception.InvalidEmailStateException;
import com.gresk.modules.email.domain.model.valueobject.ClassificationSource;
import com.gresk.modules.email.domain.model.valueobject.EmailClassification;
import com.gresk.modules.email.domain.model.valueobject.EmailContent;
import com.gresk.modules.email.domain.model.valueobject.ProcessingFailure;
import com.gresk.modules.email.domain.model.valueobject.ProcessingStatus;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EmailMessageTest {

    private static final Instant NOW = Instant.parse("2026-12-01T10:00:00Z");

    private final EmailMessage email = EmailFixtures.received("Hola", "Texto");

    @Test
    void soloUnoPuedeClasificarloALaVez() {
        assertThat(email.startProcessing(NOW)).isTrue();
        assertThat(email.startProcessing(NOW.plusSeconds(60))).isFalse();
    }

    @Test
    void siQuienLoClasificabaMuereLoRecogeOtro() {
        email.startProcessing(NOW);

        assertThat(email.startProcessing(NOW.plus(EmailMessage.PROCESSING_LEASE).plusSeconds(1))).isTrue();
        assertThat(email.getProcessingAttempts()).isEqualTo(2);
    }

    @Test
    void unaVezClasificadoNoSeVuelveAClasificar() {
        email.startProcessing(NOW);
        email.completeProcessing(EmailFixtures.by(ClassificationSource.RULES, EmailClassification.HORARIO, 0.9), NOW);

        assertThat(email.getProcessingStatus()).isEqualTo(ProcessingStatus.DONE);
        assertThat(email.getClassificationConfidence()).isEqualByComparingTo("0.90");
        assertThat(email.startProcessing(NOW.plusSeconds(3600))).isFalse();
    }

    @Test
    void cadaFalloEsperaElDobleYElUltimoLoDejaParaLaPromotora() {
        email.startProcessing(NOW);
        email.failProcessing(ProcessingFailure.AI_UNAVAILABLE, 3, NOW);
        assertThat(email.getNextAttemptAt()).isEqualTo(NOW.plusSeconds(60));

        email.startProcessing(NOW);
        email.failProcessing(ProcessingFailure.AI_UNAVAILABLE, 3, NOW);
        assertThat(email.getNextAttemptAt()).isEqualTo(NOW.plusSeconds(120));

        email.startProcessing(NOW);
        email.failProcessing(ProcessingFailure.AI_BAD_RESPONSE, 3, NOW);
        assertThat(email.getProcessingStatus()).isEqualTo(ProcessingStatus.DEAD_LETTER);
        assertThat(email.getNextAttemptAt()).isNull();
        assertThat(email.getLastError()).isEqualTo(ProcessingFailure.AI_BAD_RESPONSE);
        assertThat(email.startProcessing(NOW)).isFalse();
    }

    @Test
    void quedarseSinLimiteDeIaNoGastaIntentos() {
        email.startProcessing(NOW);
        email.postponeProcessing(ProcessingFailure.AI_LIMIT_REACHED, NOW.plusSeconds(5000));

        assertThat(email.getProcessingAttempts()).isZero();
        assertThat(email.getNextAttemptAt()).isEqualTo(NOW.plusSeconds(5000));
        assertThat(email.getProcessingStatus()).isEqualTo(ProcessingStatus.FAILED);
    }

    @Test
    void laPromotoraSoloPuedeReintentarLoQueFallo() {
        assertThatThrownBy(email::retry).isInstanceOf(InvalidEmailStateException.class);
        assertThatThrownBy(EmailFixtures.sent("sala@example.com")::retry).isInstanceOf(InvalidEmailStateException.class);

        email.startProcessing(NOW);
        email.failProcessing(ProcessingFailure.UNEXPECTED, 1, NOW);
        email.retry();

        assertThat(email.getProcessingStatus()).isEqualTo(ProcessingStatus.PENDING);
        assertThat(email.getProcessingAttempts()).isZero();
        assertThat(email.getLastError()).isNull();
    }

    @Test
    void seContestaAQuienEscribioOAQuienSeLeEscribio() {
        assertThat(email.replyRecipient()).contains("sala@example.com");
        assertThat(EmailFixtures.sent("manager@example.com").replyRecipient()).contains("manager@example.com");
        EmailMessage unknown = EmailMessage.receive(EmailFixtures.PROMOTER, "m", null, new EmailContent(null, null, null, null, null, null, null, null), NOW);
        assertThat(unknown.replyRecipient()).isEmpty();
        assertThat(unknown.isInThread()).isFalse();
    }
}
