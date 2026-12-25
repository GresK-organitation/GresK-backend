package com.gresk.modules.email.integration;

import com.gresk.support.AbstractIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

import static com.gresk.support.Callers.fan;
import static com.gresk.support.Callers.promoter;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** La API del correo tal como la usa el panel. Los datos se siembran en SQL: no depende de cómo esté hecho el módulo por dentro. */
class EmailApiIT extends AbstractIntegrationTest {

    private static final String ME = "/api/v1/promoters/me";

    @Autowired private MockMvc mvc;
    @Autowired private JdbcTemplate jdbc;

    private UUID owner;
    private UUID other;
    private UUID event;
    private UUID show;
    private String thread;

    @BeforeEach
    void seed() {
        owner = promoterRow();
        other = promoterRow();
        event = UUID.randomUUID();
        show = UUID.randomUUID();
        thread = "thread-" + UUID.randomUUID();
        jdbc.update("INSERT INTO events (id, title, promoter_id) VALUES (?, 'Festival GresK', ?)", event, owner);
        jdbc.update("INSERT INTO shows (id, promoter_id, name) VALUES (?, ?, 'Rock en la Rambla')", show, owner);
    }

    @Test
    void laBandejaTraeLosCorreosDelMasRecienteAlMasAntiguoYSinElCuerpo() throws Exception {
        email("Antiguo", 60);
        email("Reciente", 0);

        call(get(ME + "/emails"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].subject").value("Reciente"))
                .andExpect(jsonPath("$.content[0].fromAddress").value("sala@example.com"))
                .andExpect(jsonPath("$.content[0].fromName").value("Sala Apolo"))
                .andExpect(jsonPath("$.content[0].linkStatus").value("UNASSIGNED"))
                .andExpect(jsonPath("$.content[0].threadIdExternal").value(thread))
                .andExpect(jsonPath("$.content[0].processingStatus").value("DONE"))
                .andExpect(jsonPath("$.content[0].classification").value("HORARIO"))
                .andExpect(jsonPath("$.content[0].direction").value("INBOUND"))
                .andExpect(jsonPath("$.content[0].bodyText").doesNotExist());
    }

    @Test
    void elDetalleTraeElCuerpoYLosDestinatarios() throws Exception {
        UUID email = email("Horarios", 0);

        call(get(ME + "/emails/" + email))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bodyText").value("Cuerpo de Horarios"))
                .andExpect(jsonPath("$.toAddresses[0]").value("promo@example.com"))
                .andExpect(jsonPath("$.classificationConfidence").value(0.9))
                .andExpect(jsonPath("$.messageIdExternal").exists());
        call(get(ME + "/emails/" + UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("EMAIL_MESSAGE_NOT_FOUND"));
    }

    @Test
    void asignarUnCorreoAsignaTambienSuHiloYSePuedeDeshacer() throws Exception {
        UUID first = email("Alquiler", 60);
        UUID second = email("Re: Alquiler", 0);

        call(patch(ME + "/emails/" + second + "/link").contentType(APPLICATION_JSON).content("{\"showId\":\"" + show + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.showId").value(show.toString()))
                .andExpect(jsonPath("$.linkStatus").value("LINKED"));
        call(get(ME + "/emails/" + first)).andExpect(jsonPath("$.showId").value(show.toString()));

        call(delete(ME + "/emails/" + first + "/link"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.linkStatus").value("UNASSIGNED"));
        call(get(ME + "/emails/" + second)).andExpect(jsonPath("$.showId").isEmpty());

        call(patch(ME + "/emails/" + second + "/link").contentType(APPLICATION_JSON).content("{\"general\":true}"))
                .andExpect(jsonPath("$.linkStatus").value("GENERAL"));
        call(patch(ME + "/emails/" + second + "/link").contentType(APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("INVALID_LINK_REQUEST"));
        call(patch(ME + "/emails/" + second + "/link").contentType(APPLICATION_JSON).content("{\"eventId\":\"" + UUID.randomUUID() + "\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("EVENT_NOT_FOUND"));
    }

    @Test
    void laConversacionVaDelMasAntiguoAlMasReciente() throws Exception {
        email("Alquiler", 60);
        UUID second = email("Re: Alquiler", 0);

        call(get(ME + "/emails/" + second + "/thread"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].subject").value("Alquiler"))
                .andExpect(jsonPath("$.content[1].bodyText").value("Cuerpo de Re: Alquiler"));
    }

    @Test
    void elResumenDelEventoCuentaLoQueQuedaPendiente() throws Exception {
        UUID email = email("Rider", 0);
        jdbc.update("UPDATE email_messages SET event_id = ?, link_status = 'LINKED' WHERE id = ?", event, email);
        entity(email, "RIDER_ITEM", "monitores", "6 monitores", true);
        entity(email, "AMOUNT", "cache", "1800 EUR", false);
        draft(email, "PENDING_REVIEW");

        call(get(ME + "/events/" + event + "/emails/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eventName").value("Festival GresK"))
                .andExpect(jsonPath("$.emailCount").value(1))
                .andExpect(jsonPath("$.lastEmailAt").exists())
                .andExpect(jsonPath("$.pendingActions").value(1))
                .andExpect(jsonPath("$.classificationCounts.HORARIO").value(1))
                .andExpect(jsonPath("$.keyEntities.cache").value("1800 EUR"))
                .andExpect(jsonPath("$.riderPendingItems[0]").value("6 monitores"))
                .andExpect(jsonPath("$.riderVersion").isEmpty())
                .andExpect(jsonPath("$.pendingDrafts").value(1));
        call(get(ME + "/events/" + event + "/emails"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].subject").value("Rider"));
    }

    @Test
    void unBorradorSeEditaYSeDescartaUnaSolaVez() throws Exception {
        UUID draft = draft(email("Caché", 0), "PENDING_REVIEW");

        call(get(ME + "/drafts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].status").value("PENDING_REVIEW"));
        call(get(ME + "/drafts/" + draft))
                .andExpect(jsonPath("$.draft.body").value("Confirmado"))
                .andExpect(jsonPath("$.originalEmail.subject").value("Caché"));
        call(put(ME + "/drafts/" + draft).contentType(APPLICATION_JSON).content("{\"body\":\"Lo miramos\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.editedBody").value("Lo miramos"));
        call(delete(ME + "/drafts/" + draft)).andExpect(status().isNoContent());
        call(delete(ME + "/drafts/" + draft))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INVALID_DRAFT_REPLY_STATUS"));
    }

    @Test
    void elRiderDelEventoGuardaVersionesConSusDiferencias() throws Exception {
        call(get(ME + "/events/" + event + "/rider")).andExpect(status().isNoContent());

        call(put(ME + "/events/" + event + "/rider").contentType(APPLICATION_JSON).content("{\"riderData\":{\"monitores\":4},\"notes\":\"A mano\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.versionNumber").value(1))
                .andExpect(jsonPath("$.createdBy").value("MANUAL"))
                .andExpect(jsonPath("$.diffFromPrev").isEmpty());
        String second = call(put(ME + "/events/" + event + "/rider").contentType(APPLICATION_JSON).content("{\"riderData\":{\"monitores\":6}}"))
                .andExpect(jsonPath("$.versionNumber").value(2))
                .andExpect(jsonPath("$.diffFromPrev.modified[0].oldValue").value("4"))
                .andReturn().getResponse().getContentAsString().replaceAll(".*?\"id\":\"([^\"]+)\".*", "$1");

        call(get(ME + "/events/" + event + "/rider/versions"))
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].versionNumber").value(2));
        call(get(ME + "/events/" + event + "/rider/versions/" + second + "/diff")).andExpect(jsonPath("$.riderData.monitores").value(6));
        call(get(ME + "/events/" + event + "/rider/versions/" + UUID.randomUUID() + "/diff"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RIDER_VERSION_NOT_FOUND"));
        call(put(ME + "/events/" + event + "/rider").contentType(APPLICATION_JSON).content("{\"riderData\":{}}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void soloSeReintentaUnCorreoQueFallo() throws Exception {
        UUID email = email("Horarios", 0);

        call(post(ME + "/emails/" + email + "/reprocess"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INVALID_EMAIL_STATE"));
        jdbc.update("UPDATE email_messages SET processing_status = 'DEAD_LETTER', processing_attempts = 3 WHERE id = ?", email);
        call(post(ME + "/emails/" + email + "/reprocess"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.processingStatus").value("PENDING"));
    }

    @Test
    void sinGmailConectadoNoSePuedeSincronizarYConectarDaLaPaginaDeGoogle() throws Exception {
        call(post("/api/v1/email/gmail/sync-now"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("GMAIL_NOT_CONNECTED"));
        call(get("/api/v1/email/gmail/connect"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authorizationUrl").value(containsString("https://accounts.google.com/")))
                .andExpect(jsonPath("$.authorizationUrl").value(containsString("gmail.send")))
                .andExpect(jsonPath("$.authorizationUrl").value(containsString("access_type=offline")));
        call(delete("/api/v1/email/gmail/disconnect")).andExpect(status().isNoContent());
    }

    @Test
    void loDeOtraPromotoraNoSeVe() throws Exception {
        email("Privado", 0);

        mvc.perform(get(ME + "/emails").with(promoter(other))).andExpect(status().isOk()).andExpect(jsonPath("$.content", hasSize(0)));
        mvc.perform(get(ME + "/events/" + event + "/emails/summary").with(promoter(other))).andExpect(status().isNotFound());
        mvc.perform(get(ME + "/events/" + event + "/rider").with(promoter(other))).andExpect(status().isNotFound());
        mvc.perform(get(ME + "/shows/" + show + "/documents").with(promoter(other))).andExpect(status().isNotFound());
        mvc.perform(get(ME + "/shows/" + show + "/negotiations").with(promoter(other))).andExpect(status().isNotFound());
        mvc.perform(get(ME + "/emails").with(fan(owner))).andExpect(status().isForbidden());
        assertThat(mvc.perform(get(ME + "/emails")).andReturn().getResponse().getStatus()).isIn(401, 403);
    }

    private ResultActions call(MockHttpServletRequestBuilder request) throws Exception {
        return mvc.perform(request.with(promoter(owner)));
    }

    private UUID email(String subject, int minutesAgo) {
        UUID id = UUID.randomUUID();
        Timestamp at = Timestamp.from(Instant.now().minusSeconds(minutesAgo * 60L));
        jdbc.update("""
                INSERT INTO email_messages (id, promoter_id, message_id_external, thread_id_external, from_address, from_name, to_addresses,
                                            subject, body_text, classification, classification_confidence, processing_status,
                                            processing_attempts, received_at, processed_at, created_at)
                VALUES (?, ?, ?, ?, 'sala@example.com', 'Sala Apolo', '["promo@example.com"]', ?, ?, 'HORARIO', 0.90, 'DONE', 1, ?, ?, ?)
                """, id, owner, "msg-" + id, thread, subject, "Cuerpo de " + subject, at, at, at);
        return id;
    }

    private void entity(UUID email, String type, String key, String value, boolean requiresAction) {
        jdbc.update("""
                INSERT INTO email_entities (id, email_id, entity_type, entity_key, entity_value, confidence, requires_action, created_at)
                VALUES (?, ?, ?, ?, ?, 0.95, ?, now())
                """, UUID.randomUUID(), email, type, key, value, requiresAction);
    }

    private UUID draft(UUID email, String status) {
        UUID id = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO email_draft_replies (id, email_id, promoter_id, draft_type, subject, body, status, created_at)
                VALUES (?, ?, ?, 'CACHE', 'Re: Caché', 'Confirmado', ?, now())
                """, id, email, owner, status);
        return id;
    }

    private UUID promoterRow() {
        UUID id = UUID.randomUUID();
        UUID account = UUID.randomUUID();
        jdbc.update("INSERT INTO accounts (id, email, password_hash, status) VALUES (?, ?, 'x', 'ACTIVE')", account, account + "@example.com");
        jdbc.update("""
                INSERT INTO promoters (id, account_id, email, name, street, city, country)
                VALUES (?, ?, ?, 'Promotora', 'Gran Vía 1', 'Barcelona', 'España')
                """, id, account, id + "@example.com");
        return id;
    }
}
