package com.gresk.modules.email.domain.model;

import com.gresk.modules.email.EmailFixtures;
import com.gresk.modules.email.domain.exception.InvalidDraftReplyStatusException;
import com.gresk.modules.email.domain.model.valueobject.DraftReplyStatus;
import com.gresk.modules.email.domain.model.valueobject.EmailClassification;
import com.gresk.shared.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EmailDraftReplyTest {

    private final EmailDraftReply draft = EmailDraftReply.propose(EmailFixtures.received("Caché", "¿Cuánto?"), EmailClassification.CACHE, "Re: Caché", "Son 1800 EUR");

    @Test
    void seEnviaElTextoDeLaPromotoraSiLoHaCambiado() {
        assertThat(draft.effectiveBody()).isEqualTo("Son 1800 EUR");
        draft.edit("Son 2000 EUR");
        assertThat(draft.effectiveBody()).isEqualTo("Son 2000 EUR");
        draft.approve(" ");
        assertThat(draft.effectiveBody()).isEqualTo("Son 2000 EUR");
    }

    @Test
    void aprobadoNoSePuedeVolverAAprobarNiCambiarNiDescartar() {
        draft.approve("Vale");

        assertThatThrownBy(() -> draft.approve(null)).isInstanceOf(InvalidDraftReplyStatusException.class);
        assertThatThrownBy(() -> draft.edit("Otro")).isInstanceOf(InvalidDraftReplyStatusException.class);
        assertThatThrownBy(draft::discard).isInstanceOf(InvalidDraftReplyStatusException.class);
    }

    @Test
    void siNoSaleVuelveARevisionConLoQueEscribio() {
        draft.approve("Vale");
        draft.returnToReview();

        assertThat(draft.getStatus()).isEqualTo(DraftReplyStatus.PENDING_REVIEW);
        assertThat(draft.getApprovedAt()).isNull();
        assertThat(draft.effectiveBody()).isEqualTo("Vale");
    }

    @Test
    void sinAprobarNoSeDaPorEnviadoYNoAdmiteUnTextoVacio() {
        assertThatThrownBy(draft::markSent).isInstanceOf(InvalidDraftReplyStatusException.class);
        assertThatThrownBy(() -> draft.edit(" ")).isInstanceOf(ValidationException.class);
        draft.approve(null);
        draft.markSent();
        assertThat(draft.getStatus()).isEqualTo(DraftReplyStatus.SENT);
        assertThat(draft.getSentAt()).isNotNull();
    }
}
