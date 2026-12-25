package com.gresk.modules.email.domain.model.valueobject;

import com.gresk.modules.email.EmailFixtures;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EmailContentTest {

    @Test
    void loRaroSeArreglaEnLugarDePerderElCorreo() {
        EmailContent content = new EmailContent(" ", "Sala\0", null, "x".repeat(900), "Ho\0la", null, null, null);

        assertThat(content.fromAddress()).isEqualTo(EmailContent.UNKNOWN_SENDER);
        assertThat(content.fromName()).isEqualTo("Sala");
        assertThat(content.subject()).hasSize(500);
        assertThat(content.bodyText()).isEqualTo("Hola");
        assertThat(content.toAddresses()).isEmpty();
        assertThat(content.senderName()).isEqualTo("Sala");
    }

    @Test
    void elAsuntoDeLaRespuestaNoRepiteElRe() {
        assertThat(EmailFixtures.content("Alquiler", "").replySubject()).isEqualTo("Re: Alquiler");
        assertThat(EmailFixtures.content("RE: Alquiler", "").replySubject()).isEqualTo("RE: Alquiler");
        assertThat(EmailFixtures.content(null, "").replySubject()).isEqualTo("Re: ");
    }
}
