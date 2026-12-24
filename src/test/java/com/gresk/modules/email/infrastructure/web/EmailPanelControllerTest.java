package com.gresk.modules.email.infrastructure.web;

import com.gresk.modules.email.infrastructure.web.mapper.EmailWebMapper;
import com.gresk.support.ErrorHandling;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gresk.modules.email.application.usecase.*;
import com.gresk.modules.email.domain.exception.EmailMessageNotFoundException;
import com.gresk.modules.email.domain.exception.ForbiddenEmailOperationException;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.EmailMessageId;
import com.gresk.shared.domain.id.PromoterId;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class EmailPanelControllerTest {

    private static final UUID PROMOTER_ID = UUID.randomUUID();

    @Mock private GetEventEmailTimelineUseCase timeline;
    @Mock private GetEventEmailSummaryUseCase  summary;
    @Mock private GetPromoterEmailsUseCase     promoterEmails;
    @Mock private GetEmailDetailUseCase        emailDetail;
    @Mock private LinkEmailUseCase             linkToEvent;
    @Mock private ReplyToEmailUseCase          replyToEmail;
    @Mock private ReprocessEmailUseCase        reprocessEmail;
    @Mock private GetEmailThreadUseCase        emailThread;

    private MockMvc mvc;

    @AfterEach
    void cerrarSesion() {
        SecurityContextHolder.clearContext();
    }

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new EmailPanelController(
                        timeline, summary, promoterEmails, emailDetail, linkToEvent,
                        replyToEmail, reprocessEmail, emailThread,
                        new EmailWebMapper(new ObjectMapper())))
                .setControllerAdvice(ErrorHandling.advice())
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(PROMOTER_ID.toString(), null,
                        List.of(new SimpleGrantedAuthority("ROLE_PROMOTER"))));
    }

    @Test
    void laBandejaDelPromotorDevuelveSusEmails() throws Exception {
        when(promoterEmails.execute(PROMOTER_ID)).thenReturn(List.of(email("Rider actualizado")));

        mvc.perform(get("/api/v1/promoters/me/emails"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].subject").value("Rider actualizado"))
                .andExpect(jsonPath("$[0].fromAddress").value("promotor@sala.com"))
                .andExpect(jsonPath("$[0].processingStatus").value("PENDING"));
    }

    @Test
    void unEmailInexistenteDevuelve404() throws Exception {
        UUID emailId = UUID.randomUUID();
        when(emailDetail.execute(any(), any()))
                .thenThrow(new EmailMessageNotFoundException(EmailMessageId.of(emailId)));

        mvc.perform(get("/api/v1/promoters/me/emails/" + emailId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").exists());
    }

    @Test
    void unEmailDeOtroPromotorDevuelve403() throws Exception {
        when(emailDetail.execute(any(), any()))
                .thenThrow(new ForbiddenEmailOperationException("not yours"));

        mvc.perform(get("/api/v1/promoters/me/emails/" + UUID.randomUUID()))
                .andExpect(status().isForbidden());
    }

    @Test
    void elTimelineAceptaPaginacion() throws Exception {
        when(timeline.execute(any(), any(), org.mockito.ArgumentMatchers.eq(1),
                org.mockito.ArgumentMatchers.eq(5)))
                .thenReturn(List.of());

        mvc.perform(get("/api/v1/promoters/me/events/" + UUID.randomUUID() + "/emails")
                        .param("page", "1").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void responderDevuelveElMensajeEnviado() throws Exception {
        UUID emailId = UUID.randomUUID();
        when(replyToEmail.execute(emailId, PROMOTER_ID, "Re: Rider", "Confirmado"))
                .thenReturn(email("Re: Rider"));

        mvc.perform(post("/api/v1/promoters/me/emails/" + emailId + "/reply")
                        .contentType(APPLICATION_JSON)
                        .content("{\"subject\":\"Re: Rider\",\"body\":\"Confirmado\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subject").value("Re: Rider"))
                .andExpect(jsonPath("$.direction").value("INBOUND"));
    }

    @Test
    void responderSinGmailConectadoDevuelve409() throws Exception {
        when(replyToEmail.execute(any(), any(), any(), any()))
                .thenThrow(new com.gresk.modules.email.domain.exception.GmailNotConnectedException("Conecta tu Gmail"));

        mvc.perform(post("/api/v1/promoters/me/emails/" + UUID.randomUUID() + "/reply")
                        .contentType(APPLICATION_JSON)
                        .content("{\"body\":\"Hola\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Conecta tu Gmail"));
    }

    @Test
    void reprocesarUnEmailYaProcesadoDevuelve409() throws Exception {
        when(reprocessEmail.execute(any(), any()))
                .thenThrow(new com.gresk.modules.email.domain.exception.InvalidEmailStateException("ya procesado"));

        mvc.perform(post("/api/v1/promoters/me/emails/" + UUID.randomUUID() + "/reprocess"))
                .andExpect(status().isConflict());
    }

    @Test
    void elHiloDevuelveLaConversacion() throws Exception {
        UUID emailId = UUID.randomUUID();
        when(emailThread.execute(emailId, PROMOTER_ID)).thenReturn(List.of(email("Uno"), email("Dos")));

        mvc.perform(get("/api/v1/promoters/me/emails/" + emailId + "/thread"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].subject").value("Dos"));
    }

    @Test
    void responderConFicherosPasaLosAdjuntosAlCasoDeUso() throws Exception {
        UUID emailId = UUID.randomUUID();
        when(replyToEmail.execute(any(), any(), any(), any(), any())).thenReturn(email("Re: Rider"));

        var data = new org.springframework.mock.web.MockMultipartFile(
                "data", "", "application/json", "{\"body\":\"Adjunto\"}".getBytes());
        var file = new org.springframework.mock.web.MockMultipartFile(
                "files", "propuesta.pdf", "application/pdf", "%PDF-1.4".getBytes());

        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .multipart("/api/v1/promoters/me/emails/" + emailId + "/reply").file(data).file(file))
                .andExpect(status().isOk());

        var captor = org.mockito.ArgumentCaptor.forClass(java.util.List.class);
        org.mockito.Mockito.verify(replyToEmail).execute(any(), any(), any(), any(), captor.capture());
        org.junit.jupiter.api.Assertions.assertEquals(1, captor.getValue().size());
    }

    @Test
    void unAdjuntoRechazadoDevuelve422() throws Exception {
        when(replyToEmail.execute(any(), any(), any(), any(), any()))
                .thenThrow(new com.gresk.modules.email.domain.exception.AttachmentRejectedException("«a.exe»: Tipo no permitido"));
        var data = new org.springframework.mock.web.MockMultipartFile(
                "data", "", "application/json", "{\"body\":\"Hola\"}".getBytes());

        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .multipart("/api/v1/promoters/me/emails/" + UUID.randomUUID() + "/reply").file(data))
                .andExpect(status().isUnprocessableEntity());
    }

    private EmailMessage email(String subject) {
        return EmailMessage.receive(
                PromoterId.of(PROMOTER_ID), "msg-1", "thread-1",
                "promotor@sala.com", "Sala Apolo", List.of(),
                subject, "cuerpo", null, null, Instant.now());
    }
}
