package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.EmailFixtures;
import com.gresk.modules.email.api.event.ThreadActivityEvent;
import com.gresk.modules.email.domain.exception.GmailHistoryExpiredException;
import com.gresk.modules.email.domain.exception.GmailNotConnectedException;
import com.gresk.modules.email.domain.exception.GmailUnavailableException;
import com.gresk.modules.email.domain.exception.InvalidOAuthStateException;
import com.gresk.modules.email.domain.exception.ScannerUnavailableException;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.GmailAccount;
import com.gresk.modules.email.domain.model.valueobject.AttachmentKind;
import com.gresk.modules.email.domain.model.valueobject.EmailLink;
import com.gresk.modules.email.domain.model.valueobject.GmailStatus;
import com.gresk.modules.email.domain.model.valueobject.GmailSyncFailure;
import com.gresk.modules.email.domain.model.valueobject.GmailTokens;
import com.gresk.modules.email.domain.model.valueobject.IncomingEmail.AttachmentRef;
import com.gresk.modules.email.domain.model.valueobject.IncomingEmail;
import com.gresk.modules.email.domain.port.out.GmailMailboxPort;
import com.gresk.modules.email.domain.port.out.MalwareScannerPort;
import com.gresk.shared.domain.exception.ValidationException;
import com.gresk.shared.domain.id.PromoterId;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GmailSyncTest {

    private static final PromoterId PROMOTER = EmailFixtures.PROMOTER;

    private final InMemoryEmail module = new InMemoryEmail();
    private final HandleGmailNotificationService notifications = new HandleGmailNotificationService(module.accounts, module.gmailAccounts, module.launcher);

    @Test
    void elMismoAvisoDosVecesNoDuplicaNadaNiVuelveAPreguntar() {
        connect(100L);
        changes(100, 120, "m1", "m2");

        notifications.execute("PROMO@example.com", 120);
        notifications.execute("promo@example.com", 120);
        notifications.execute("promo@example.com", 110);

        assertThat(module.emails.all).hasSize(2);
        assertThat(account().getLastHistoryId()).isEqualTo(120);
        verify(module.mailbox, times(1)).changesSince(any(), eq(100L), eq("Label_7"));
    }

    @Test
    void siUnMensajeFallaLosDemasEntranYLaPosicionNoAvanza() {
        connect(100L);
        changes(100, 120, "m1", "m2");
        when(module.mailbox.read(any(), eq("m1"))).thenThrow(new GmailUnavailableException("500"));

        notifications.execute("promo@example.com", 120);

        assertThat(module.emails.only().getExternalMessageId()).isEqualTo("m2");
        assertThat(account().getLastHistoryId()).isEqualTo(100);
        assertThat(account().getLastError()).isEqualTo(GmailSyncFailure.MESSAGES_PENDING);

        doReturn(Optional.of(EmailFixtures.incoming("m1", "Asunto"))).when(module.mailbox).read(any(), eq("m1"));
        new SyncMailboxesService(module.accounts, module.launcher).execute();
        assertThat(module.emails.all).hasSize(2);
        assertThat(account().getLastHistoryId()).isEqualTo(120);
        assertThat(account().getLastError()).isNull();
    }

    @Test
    void siElAntivirusNoContestaElFicheroSeTraeEnLaSiguiente() {
        connect(100L);
        changes(100, 120, "m1");
        when(module.mailbox.read(any(), eq("m1"))).thenReturn(Optional.of(
                EmailFixtures.incoming("m1", "Contrato", new AttachmentRef("0.1", "a1", "contrato.pdf", "application/pdf"))));
        when(module.mailbox.download(any(), any(), any())).thenReturn("%PDF-1.7".getBytes());
        when(module.antivirus.scan(any())).thenThrow(new ScannerUnavailableException("caído", null)).thenReturn(MalwareScannerPort.ScanResult.ok());

        module.launcher.launch(PROMOTER);
        assertThat(module.attachments.all).isEmpty();
        module.launcher.launch(PROMOTER);

        assertThat(module.attachments.only().getKind()).isEqualTo(AttachmentKind.CONTRATO);
        assertThat(module.emails.all).hasSize(1);
    }

    @Test
    void siGmailOlvidaElHistorialSeLeenLosUltimosYSeSigueDesdeAhora() {
        connect(100L);
        when(module.mailbox.changesSince(any(), anyLong(), any())).thenThrow(new GmailHistoryExpiredException());
        when(module.mailbox.profile(any())).thenReturn(new GmailMailboxPort.Profile("promo@example.com", 900L));
        when(module.mailbox.recentMessageIds(any(), eq("Label_7"), anyInt())).thenReturn(List.of("m1", "borrador"));
        incoming("m1");
        when(module.mailbox.read(any(), eq("borrador"))).thenReturn(Optional.empty());

        module.launcher.launch(PROMOTER);

        assertThat(module.emails.all).hasSize(1);
        assertThat(account().getLastHistoryId()).isEqualTo(900);
    }

    @Test
    void sinPosicionSeEmpiezaDesdeAhora() {
        connect(null);
        when(module.mailbox.profile(any())).thenReturn(new GmailMailboxPort.Profile("promo@example.com", 50L));
        module.launcher.launch(PROMOTER);
        assertThat(account().getLastHistoryId()).isEqualTo(50);
        assertThat(module.emails.all).isEmpty();
    }

    @Test
    void siGoogleRetiraElPermisoSeApuntaYNoSeInsiste() {
        module.accounts.save(GmailAccount.connect(PROMOTER, "promo@example.com", new GmailTokens("viejo", "r", Instant.now()), 100L));
        when(module.google.refresh(any())).thenThrow(GmailNotConnectedException.authorizationLost());

        module.launcher.launch(PROMOTER);
        notifications.execute("promo@example.com", 120);

        assertThat(account().getStatus()).isEqualTo(GmailStatus.EXPIRED);
        verify(module.google, times(1)).refresh(any());
        assertThatThrownBy(() -> module.gmailAccounts.get(PROMOTER)).isInstanceOf(GmailNotConnectedException.class);
    }

    @Test
    void lasCredencialesCaducadasSeRenuevanYSeGuardan() {
        GmailAccount old = GmailAccount.connect(PROMOTER, "promo@example.com", new GmailTokens("viejo", "r", Instant.now()), 100L);
        old.readOnly(EmailFixtures.LABEL);
        module.accounts.save(old);
        when(module.google.refresh(any())).thenReturn(EmailFixtures.TOKENS);
        changes(100, 100);
        module.launcher.launch(PROMOTER);
        assertThat(account().getTokens()).isEqualTo(EmailFixtures.TOKENS);
    }

    @Test
    void unErrorInesperadoSueltaLaReserva() {
        connect(100L);
        when(module.mailbox.changesSince(any(), anyLong(), any())).thenThrow(new IllegalStateException("roto"));
        module.launcher.launch(PROMOTER);
        assertThat(account().getLastError()).isEqualTo(GmailSyncFailure.UNEXPECTED);
        assertThat(account().getSyncingUntil()).isNull();
    }

    @Test
    void loQueEnviaDesdeSuGmailSigueASuConversacionSinClasificarse() {
        EmailMessage first = module.emails.save(EmailFixtures.received("Alquiler", ""));
        first.assignTo(EmailLink.general());
        IncomingEmail own = new IncomingEmail("m9", "thread-1", EmailFixtures.content("Re: Alquiler", ""), Instant.now(), true, List.of());

        EmailMessage sent = module.ingest.execute(PROMOTER, own);

        assertThat(sent.isOutbound()).isTrue();
        assertThat(sent.getLink()).isEqualTo(EmailLink.general());
        assertThat(module.published).containsExactly(new ThreadActivityEvent(PROMOTER.value(), "thread-1"));
        assertThat(module.ingest.execute(PROMOTER, own)).isSameAs(sent);
    }

    @Test
    void sePuedenPedirLosUltimosAhora() {
        SyncRecentEmailsService recent = new SyncRecentEmailsService(module.gmailAccounts, module.mailbox, module.importer);
        assertThatThrownBy(() -> recent.execute(PROMOTER.value(), 10)).isInstanceOf(GmailNotConnectedException.class);
        connect(1L);
        when(module.mailbox.recentMessageIds(any(), eq("Label_7"), eq(100))).thenReturn(List.of("m1"));
        incoming("m1");
        assertThat(recent.execute(PROMOTER.value(), 5000)).isEqualTo(1);
    }

    @Test
    void conectarEmpiezaEnLaPosicionActualYPideAvisos() {
        GmailOAuthStates states = new GmailOAuthStates();
        when(module.google.exchange("code")).thenReturn(EmailFixtures.TOKENS);
        when(module.google.authorizationUrl(any())).thenAnswer(call -> call.getArgument(0));
        when(module.mailbox.profile(any())).thenReturn(new GmailMailboxPort.Profile("promo@example.com", 70L));
        when(module.mailbox.watch(any())).thenReturn(Optional.of(Instant.now().plusSeconds(600_000)));
        CompleteGmailConnectionService complete = connection(states);

        String state = new StartGmailConnectionService(states, module.google).execute(PROMOTER.value());
        complete.execute("code", state);

        assertThat(account().getLastHistoryId()).isEqualTo(70);
        assertThat(account().getWatchExpiresAt()).isNotNull();
        assertThatThrownBy(() -> complete.execute("code", state)).isInstanceOf(InvalidOAuthStateException.class);
        assertThatThrownBy(() -> complete.execute("code", null)).isInstanceOf(InvalidOAuthStateException.class);
    }

    @Test
    void volverAConectarElMismoBuzonNoPierdeLoQueLlegoEntretantoYOtroEmpiezaDeCero() {
        connect(100L);
        account().failSync(GmailSyncFailure.AUTHORIZATION_LOST);
        when(module.google.exchange(any())).thenReturn(EmailFixtures.TOKENS);
        when(module.mailbox.profile(any())).thenReturn(new GmailMailboxPort.Profile("promo@example.com", 200L), new GmailMailboxPort.Profile("otra@example.com", 5L));
        when(module.mailbox.watch(any())).thenThrow(new GmailUnavailableException("500"));
        changes(100, 200, "m1");
        GmailOAuthStates states = new GmailOAuthStates();

        connection(states).execute("code", states.issue(PROMOTER));
        assertThat(module.emails.all).hasSize(1);
        assertThat(account().getStatus()).isEqualTo(GmailStatus.CONNECTED);

        connection(states).execute("code", states.issue(PROMOTER));
        assertThat(account().getGmailAddress()).isEqualTo("otra@example.com");
        assertThat(account().getLastHistoryId()).isEqualTo(5);
        assertThat(account().getLabel()).as("las etiquetas son de cada buzón").isNull();
    }

    @Test
    void losAvisosSeRenuevanYDesconectarLosParaAunqueGmailFalle() {
        connect(100L);
        when(module.mailbox.watch(any())).thenThrow(new GmailUnavailableException("500")).thenThrow(new IllegalStateException("roto"))
                .thenReturn(Optional.of(Instant.now().plusSeconds(600_000)));
        RenewGmailWatchesService renew = new RenewGmailWatchesService(module.accounts, new GmailWatches(module.gmailAccounts, module.mailbox));
        for (int i = 0; i < 4; i++) renew.execute();
        verify(module.mailbox, times(3)).watch(any());

        doThrow(new GmailUnavailableException("500")).when(module.mailbox).stopWatch(any());
        DisconnectGmailService disconnect = new DisconnectGmailService(module.accounts, module.gmailAccounts, module.mailbox);
        disconnect.execute(PROMOTER.value());
        disconnect.execute(PROMOTER.value());
        assertThat(module.accounts.all).isEmpty();
    }

    @Test
    void sinEtiquetaNoSeLeeNingunCorreo() {
        module.accounts.save(GmailAccount.connect(PROMOTER, "promo@example.com", EmailFixtures.TOKENS, 100L));
        when(module.mailbox.profile(any())).thenReturn(new GmailMailboxPort.Profile("promo@example.com", 120L));

        notifications.execute("promo@example.com", 120);

        assertThat(new SyncRecentEmailsService(module.gmailAccounts, module.mailbox, module.importer).execute(PROMOTER.value(), 10)).isZero();
        assertThat(account().getLastHistoryId()).as("lo de antes de elegirla no se trae después").isEqualTo(120);
        verify(module.mailbox, never()).changesSince(any(), anyLong(), any());
        verify(module.mailbox, never()).read(any(), any());
    }

    @Test
    void soloSeEligeUnaEtiquetaQueExista() {
        ChooseGmailLabelService choose = new ChooseGmailLabelService(new ListGmailLabelsService(module.gmailAccounts, module.mailbox), module.gmailAccounts);
        assertThatThrownBy(() -> choose.execute(PROMOTER.value(), "Label_7")).isInstanceOf(GmailNotConnectedException.class);
        module.accounts.save(GmailAccount.connect(PROMOTER, "promo@example.com", EmailFixtures.TOKENS, 100L));
        when(module.mailbox.labels(any())).thenReturn(List.of(EmailFixtures.LABEL));

        assertThatThrownBy(() -> choose.execute(PROMOTER.value(), "Label_9")).isInstanceOf(ValidationException.class);
        assertThat(choose.execute(PROMOTER.value(), "Label_7").getLabel()).isEqualTo(EmailFixtures.LABEL);
        assertThat(account().getLabel()).isEqualTo(EmailFixtures.LABEL);
    }

    private CompleteGmailConnectionService connection(GmailOAuthStates states) {
        return new CompleteGmailConnectionService(states, module.google, module.mailbox, module.accounts,
                new GmailWatches(module.gmailAccounts, module.mailbox), module.launcher, module.transaction);
    }

    private void connect(Long historyId) {
        module.accounts.save(EmailFixtures.account(historyId));
    }

    private GmailAccount account() {
        return module.accounts.all.get(PROMOTER);
    }

    private void changes(long from, long to, String... messageIds) {
        when(module.mailbox.changesSince(any(), eq(from), eq("Label_7"))).thenReturn(new GmailMailboxPort.Changes(List.of(messageIds), to));
        for (String id : messageIds) incoming(id);
    }

    private void incoming(String id) {
        when(module.mailbox.read(any(), eq(id))).thenReturn(Optional.of(EmailFixtures.incoming(id, "Asunto")));
    }
}
