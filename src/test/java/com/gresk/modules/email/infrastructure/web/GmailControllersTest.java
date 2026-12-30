package com.gresk.modules.email.infrastructure.web;

import com.gresk.modules.email.EmailFixtures;
import com.gresk.modules.email.application.port.in.ChooseGmailLabelUseCase;
import com.gresk.modules.email.application.port.in.CompleteGmailConnectionUseCase;
import com.gresk.modules.email.application.port.in.DisconnectGmailUseCase;
import com.gresk.modules.email.application.port.in.GetGmailAccountUseCase;
import com.gresk.modules.email.application.port.in.HandleGmailNotificationUseCase;
import com.gresk.modules.email.application.port.in.ListGmailLabelsUseCase;
import com.gresk.modules.email.application.port.in.StartGmailConnectionUseCase;
import com.gresk.modules.email.application.port.in.SyncRecentEmailsUseCase;
import com.gresk.modules.email.domain.exception.InvalidOAuthStateException;
import com.gresk.modules.email.domain.model.GmailAccount;
import com.gresk.modules.email.domain.model.valueobject.GmailSyncFailure;
import com.gresk.modules.email.infrastructure.adapter.gmail.PubSubPushVerifier;
import com.gresk.modules.email.infrastructure.web.mapper.EmailWebMapper;
import com.gresk.shared.domain.exception.InvalidWebhookCredentialsException;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.support.WebSliceTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.gresk.modules.email.EmailFixtures.PROMOTER;
import static com.gresk.support.Callers.fan;
import static com.gresk.support.Callers.promoter;
import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebSliceTest({GmailAccountController.class, GmailWebhookController.class, EmailWebMapper.class, SecurityContextService.class})
class GmailControllersTest {

    private static final String SETTINGS = "/promoter/emails/settings";

    @Autowired private MockMvc mvc;
    @MockitoBean private GetGmailAccountUseCase getAccount;
    @MockitoBean private StartGmailConnectionUseCase start;
    @MockitoBean private CompleteGmailConnectionUseCase complete;
    @MockitoBean private DisconnectGmailUseCase disconnect;
    @MockitoBean private SyncRecentEmailsUseCase syncRecent;
    @MockitoBean private ListGmailLabelsUseCase listLabels;
    @MockitoBean private ChooseGmailLabelUseCase chooseLabel;
    @MockitoBean private HandleGmailNotificationUseCase notifications;
    @MockitoBean private PubSubPushVerifier verifier;

    @Test
    void elEstadoDiceSiHayQueVolverAConectar() throws Exception {
        UUID promoter = PROMOTER.value();
        GmailAccount account = EmailFixtures.account(1L);
        when(getAccount.execute(promoter)).thenReturn(Optional.empty(), Optional.of(account));

        mvc.perform(get("/api/v1/email/gmail/status").with(promoter(promoter))).andExpect(jsonPath("$.connected").value(false));
        account.failSync(GmailSyncFailure.AUTHORIZATION_LOST);
        mvc.perform(get("/api/v1/email/gmail/status").with(promoter(promoter))).andExpect(status().isOk())
                .andExpect(jsonPath("$.connected").value(false)).andExpect(jsonPath("$.gmailAddress").value("promo@example.com"))
                .andExpect(jsonPath("$.status").value("EXPIRED")).andExpect(jsonPath("$.lastError").value("AUTHORIZATION_LOST"))
                .andExpect(jsonPath("$.label.name").value("Conciertos"));
        mvc.perform(get("/api/v1/email/gmail/status").with(fan(promoter))).andExpect(status().isForbidden());
    }

    @Test
    void laPromotoraEligeLaEtiquetaDeLosCorreosQueSeLeen() throws Exception {
        UUID promoter = PROMOTER.value();
        when(listLabels.execute(promoter)).thenReturn(List.of(EmailFixtures.LABEL));
        when(chooseLabel.execute(promoter, "Label_7")).thenReturn(EmailFixtures.account(1L));

        mvc.perform(get("/api/v1/email/gmail/labels").with(promoter(promoter))).andExpect(jsonPath("$[0].id").value("Label_7"));
        chooseLabel(promoter(promoter), "{\"labelId\": \"Label_7\"}").andExpect(status().isOk()).andExpect(jsonPath("$.label.id").value("Label_7"));
        chooseLabel(promoter(promoter), "{}").andExpect(status().isBadRequest());
        chooseLabel(fan(promoter), "{\"labelId\": \"Label_7\"}").andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/email/gmail/labels").with(fan(promoter))).andExpect(status().isForbidden());
    }

    private ResultActions chooseLabel(RequestPostProcessor caller, String body) throws Exception {
        return mvc.perform(put("/api/v1/email/gmail/label").with(caller).contentType(APPLICATION_JSON).content(body));
    }

    @Test
    void laVueltaDeGoogleSiempreAcabaEnLosAjustes() throws Exception {
        callback("?error=access_denied&state=s", "error=GMAIL_ACCESS_DENIED");
        callback("?code=c&state=s", "connected=true");
        doThrow(new InvalidOAuthStateException()).when(complete).execute(any(), any());
        callback("?code=c", "error=INVALID_OAUTH_STATE");
    }

    @Test
    void unAvisoSeAtiendeYUnoIlegibleNoSeRepite() throws Exception {
        webhook("{\"emailAddress\": \"promo@example.com\", \"historyId\": 120}").andExpect(status().isNoContent());
        verify(notifications).execute("promo@example.com", 120);
        webhook("no es json").andExpect(status().isNoContent());
        webhook("{\"historyId\": 5}").andExpect(status().isNoContent());
        push("***").andExpect(status().isNoContent());
        verifyNoMoreInteractions(notifications);
    }

    @Test
    void unAvisoDeOtroOrigenSeRechazaSinMirarlo() throws Exception {
        doThrow(new InvalidWebhookCredentialsException()).when(verifier).verify(any(), any());
        webhook("{\"emailAddress\": \"promo@example.com\", \"historyId\": 120}").andExpect(status().isUnauthorized());
        verifyNoInteractions(notifications);
    }

    @Test
    void unAvisoSinMensajeEsUnaPeticionMalHecha() throws Exception {
        mvc.perform(post("/api/v1/email/gmail/webhook").contentType(APPLICATION_JSON).content("{}")).andExpect(status().isBadRequest());
    }

    private void callback(String query, String expected) throws Exception {
        mvc.perform(get("/api/v1/email/gmail/callback" + query)).andExpect(status().isFound())
                .andExpect(header().string("Location", endsWith(SETTINGS + "?" + expected)));
    }

    private ResultActions webhook(String notification) throws Exception {
        return push(Base64.getEncoder().encodeToString(notification.getBytes()));
    }

    private ResultActions push(String data) throws Exception {
        return mvc.perform(post("/api/v1/email/gmail/webhook").param("token", "t").contentType(APPLICATION_JSON)
                .content("{\"message\": {\"data\": \"" + data + "\", \"messageId\": \"1\"}, \"subscription\": \"s\"}"));
    }
}
