package com.gresk.modules.agenda.application.usecase;

import com.gresk.modules.agenda.application.command.CompleteCalendarConnectionCommand;
import com.gresk.modules.agenda.application.command.HandleCalendarWebhookCommand;
import com.gresk.modules.agenda.application.dto.SyncResult;
import com.gresk.modules.agenda.domain.exception.CalendarAccountAlreadyConnectedException;
import com.gresk.modules.agenda.domain.exception.CalendarAccountNotFoundException;
import com.gresk.modules.agenda.domain.exception.CalendarAuthorizationLostException;
import com.gresk.modules.agenda.domain.exception.CalendarProviderFailedException;
import com.gresk.modules.agenda.domain.exception.InvalidOAuthStateException;
import com.gresk.modules.agenda.domain.exception.UnsupportedCalendarProviderException;
import com.gresk.modules.agenda.domain.model.AgendaEntry;
import com.gresk.modules.agenda.domain.model.AgendaEntryId;
import com.gresk.modules.agenda.domain.model.CalendarEventMapping;
import com.gresk.modules.agenda.domain.model.CalendarSyncAccount;
import com.gresk.modules.agenda.domain.model.CalendarSyncAccountId;
import com.gresk.modules.agenda.domain.model.valueobject.CalendarProvider;
import com.gresk.modules.agenda.domain.model.valueobject.EntryDetails;
import com.gresk.modules.agenda.domain.model.valueobject.EntryType;
import com.gresk.modules.agenda.domain.model.valueobject.ExternalChanges;
import com.gresk.modules.agenda.domain.model.valueobject.ExternalEvent;
import com.gresk.modules.agenda.domain.model.valueobject.OAuthTokenRef;
import com.gresk.modules.agenda.domain.model.valueobject.SyncFailure;
import com.gresk.modules.agenda.domain.model.valueobject.SyncStatus;
import com.gresk.modules.agenda.domain.model.valueobject.WatchChannel;
import com.gresk.modules.agenda.domain.port.out.AgendaEntryRepository;
import com.gresk.modules.agenda.domain.port.out.CalendarEventMappingRepository;
import com.gresk.modules.agenda.domain.port.out.CalendarSyncAccountRepository;
import com.gresk.modules.agenda.domain.port.out.ExternalCalendarPort;
import com.gresk.shared.domain.exception.InvalidWebhookCredentialsException;
import com.gresk.shared.domain.id.PromoterId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionOperations;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** La sincronización con repositorios en memoria y un proveedor simulado. */
class CalendarServicesTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final PromoterId OWNER = PromoterId.of(PROMOTER);
    private static final Instant SOON = Instant.now().plus(5, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS);
    private static final OAuthTokenRef TOKENS = new OAuthTokenRef("a", "r", Instant.now().plus(1, ChronoUnit.DAYS));

    private final Map<CalendarSyncAccountId, CalendarSyncAccount> stored = new LinkedHashMap<>();
    private final Map<AgendaEntryId, AgendaEntry> agenda = new LinkedHashMap<>();
    private final List<CalendarEventMapping> mapped = new ArrayList<>();
    private final TransactionOperations transaction = TransactionOperations.withoutTransaction();
    private final CalendarSyncAccountRepository accounts = mock(CalendarSyncAccountRepository.class);
    private final AgendaEntryRepository entries = mock(AgendaEntryRepository.class);
    private final CalendarEventMappingRepository mappings = mock(CalendarEventMappingRepository.class);
    private final ExternalCalendarPort google = mock(ExternalCalendarPort.class);

    private CalendarProviders providers;
    private CalendarAccounts helper;
    private SyncCalendarService sync;

    @BeforeEach
    void setUp() {
        when(google.provider()).thenReturn(CalendarProvider.GOOGLE);
        when(google.isConfigured()).thenReturn(true);
        when(google.canWatch()).thenReturn(true);
        when(google.pull(any(), any())).thenReturn(new ExternalChanges(List.of(), List.of(), "s1"));
        when(google.connect("codigo")).thenReturn(new ExternalCalendarPort.Connection(TOKENS, "yo@example.com"));
        when(accounts.save(any())).thenAnswer(call -> {
            CalendarSyncAccount account = call.getArgument(0);
            stored.put(account.getId(), account);
            return account;
        });
        when(accounts.findById(any())).thenAnswer(call -> Optional.ofNullable(stored.get(call.<CalendarSyncAccountId>getArgument(0))));
        when(accounts.findByIdForUpdate(any())).thenAnswer(call -> Optional.ofNullable(stored.get(call.<CalendarSyncAccountId>getArgument(0))));
        when(accounts.findByPromoterAndProvider(any(), any())).thenAnswer(call -> stored.values().stream()
                .filter(account -> account.getPromoterId().equals(call.getArgument(0))).findFirst());
        when(accounts.findSyncable()).thenAnswer(call -> List.copyOf(stored.keySet()));
        when(entries.save(any())).thenAnswer(call -> {
            AgendaEntry entry = call.getArgument(0);
            agenda.put(entry.getId(), entry);
            return entry;
        });
        when(entries.findAll(any())).thenAnswer(call -> agenda.values().stream()
                .filter(entry -> call.<Collection<AgendaEntryId>>getArgument(0).contains(entry.getId())).toList());
        when(entries.findNotIn(any(), any(), any(), anyInt())).thenAnswer(call -> agenda.values().stream()
                .filter(entry -> mapped.stream().noneMatch(mapping -> mapping.entryId().equals(entry.getId()))).toList());
        doAnswer(call -> agenda.remove(call.<AgendaEntryId>getArgument(0))).when(entries).delete(any());
        doAnswer(call -> {
            CalendarEventMapping saved = call.getArgument(0);
            mapped.removeIf(mapping -> mapping.entryId().equals(saved.entryId()));
            return mapped.add(saved);
        }).when(mappings).save(any());
        when(mappings.findByExternalIds(any(), any())).thenAnswer(call -> mapped.stream()
                .filter(mapping -> call.<Collection<String>>getArgument(1).contains(mapping.externalEventId())).toList());
        doAnswer(call -> mapped.remove(call.<CalendarEventMapping>getArgument(0))).when(mappings).delete(any());

        providers = new CalendarProviders(List.of(google));
        helper = new CalendarAccounts(accounts, providers, transaction);
        sync = new SyncCalendarService(helper, providers, new ExternalChangesApplier(entries, mappings, transaction), entries, mappings);
    }

    private CalendarSyncAccount account(OAuthTokenRef tokens) {
        return accounts.save(CalendarSyncAccount.connect(OWNER, CalendarProvider.GOOGLE, "yo@example.com", tokens, "secreto"));
    }

    private SyncResult sync(CalendarSyncAccount account, ExternalChanges changes) {
        when(google.pull(any(), any())).thenReturn(changes);
        return sync.execute(account.getId().value(), PROMOTER);
    }

    private static ExternalChanges changed(ExternalEvent... events) {
        return new ExternalChanges(List.of(events), List.of(), "s");
    }

    @Test
    @DisplayName("Trae, actualiza y borra sin tocar lo que el calendario no conoce")
    void sync_traeLosCambios() {
        CalendarSyncAccount account = account(TOKENS);
        assertThat(sync(account, changed(new ExternalEvent("e1", null, SOON, null, false, "v1"), new ExternalEvent("e2", "Sin fecha", null, null, false, "v1")))
                .pulledCount()).isEqualTo(1);
        AgendaEntry imported = agenda.values().iterator().next();
        assertThat(imported.getDetails().title()).isEqualTo("(Sin título)");
        imported.edit(new EntryDetails("Mío", "Mi nota", SOON, null, false, null, null, null, 15));

        assertThat(sync(account, changed(new ExternalEvent("e1", "Eco", SOON, null, false, "v1"))).pulledCount()).as("misma versión").isZero();
        assertThat(imported.getDetails().title()).isEqualTo("Mío");

        sync(account, changed(new ExternalEvent("e1", "L".repeat(300), SOON.plusSeconds(60), null, false, "v2")));
        assertThat(imported.getDetails().title()).hasSize(255);
        assertThat(imported.getDetails().description()).isEqualTo("Mi nota");

        agenda.remove(imported.getId());
        assertThat(sync(account, changed(new ExternalEvent("e1", "Borrada aquí", SOON, null, false, "v3"))).pulledCount()).isZero();
        sync(account, new ExternalChanges(List.of(), List.of("e1", "desconocido"), "s9"));
        assertThat(mapped).isEmpty();
        assertThat(account.getSyncToken()).isEqualTo("s9");
        verify(google, never()).push(any(), any());
    }

    @Test
    void sync_llevaLasNuevasUnaVez() {
        CalendarSyncAccount account = account(TOKENS);
        entries.save(AgendaEntry.create(OWNER, EntryType.APPOINTMENT, EntryDetails.of("Local", SOON, null, false), null));
        when(google.push(any(), any())).thenReturn(new ExternalCalendarPort.PushedEvent("g1", "v1"));
        assertThat(sync(account, changed()).pushedCount()).isEqualTo(1);
        assertThat(sync(account, changed(new ExternalEvent("g1", "Local", SOON, null, false, "v1"))).pushedCount()).isZero();
        assertThat(agenda).as("su propio eco no crea otra").hasSize(1);
        verify(google, times(1)).push(any(), any());
    }

    @Test
    void sync_conElTokenCaducado_loRenuevaYLoGuarda() {
        CalendarSyncAccount account = account(new OAuthTokenRef("viejo", "r", Instant.EPOCH));
        when(google.refresh(any())).thenReturn(TOKENS);
        sync(account, changed());
        verify(google).pull(TOKENS, null);
        assertThat(account.getTokens()).isEqualTo(TOKENS);
    }

    @Test
    void sync_siFalla_quedaApuntadoYSeSuelta() {
        CalendarSyncAccount account = account(TOKENS);
        when(google.pull(any(), any())).thenThrow(new CalendarProviderFailedException(CalendarProvider.GOOGLE, "500"));
        UUID id = account.getId().value();
        assertThatThrownBy(() -> sync.execute(id, PROMOTER)).isInstanceOf(CalendarProviderFailedException.class);
        assertThat(account.getStatus()).isEqualTo(SyncStatus.ERROR);
        assertThat(account.getLastError()).isEqualTo("PROVIDER_FAILED");
        assertThat(account.getSyncingUntil()).isNull();
        assertThatThrownBy(() -> sync.execute(id, UUID.randomUUID())).isInstanceOf(CalendarAccountNotFoundException.class);
    }

    @Test
    @DisplayName("El repaso de cada 15 minutos incluye las que fallaron y no se para en ninguna")
    void syncAll_nuncaLanza() {
        CalendarSyncAccount busy = account(TOKENS);
        busy.startSync(Instant.now());
        CalendarSyncAccount fine = account(TOKENS);
        fine.failSync(SyncFailure.PROVIDER_FAILED);
        CalendarSyncAccount broken = account(new OAuthTokenRef("x", "roto", Instant.EPOCH));
        when(google.refresh(any())).thenThrow(new IllegalArgumentException("inesperado"));
        CalendarSyncLauncher launcher = new CalendarSyncLauncher(sync);

        new SyncAllCalendarsService(accounts, launcher).execute();

        assertThat(fine.getStatus()).isEqualTo(SyncStatus.CONNECTED);
        assertThat(broken.getLastError()).isEqualTo("UNEXPECTED");
        assertThat(busy.getLastSyncedAt()).isNull();
        when(google.pull(any(), any())).thenThrow(new CalendarAuthorizationLostException(CalendarProvider.GOOGLE));
        launcher.launch(fine);
        assertThat(fine.getStatus()).isEqualTo(SyncStatus.TOKEN_EXPIRED);
    }

    @Test
    void connect_yVolverAConectar_esLaMismaCuenta() {
        CalendarOAuthStates states = new CalendarOAuthStates();
        when(google.authorizationUrl(any())).thenAnswer(call -> call.getArgument(0));
        var authorize = new GetCalendarAuthorizationUrlService(states, providers);
        var complete = new CompleteCalendarConnectionService(states, providers, accounts, mappings, transaction);

        String state = authorize.execute(PROMOTER, CalendarProvider.GOOGLE);
        CalendarSyncAccount account = complete.execute(new CompleteCalendarConnectionCommand(CalendarProvider.GOOGLE, state, "codigo"));
        assertThatThrownBy(() -> complete.execute(new CompleteCalendarConnectionCommand(CalendarProvider.GOOGLE, state, "codigo")))
                .isInstanceOf(InvalidOAuthStateException.class);
        String again = authorize.execute(PROMOTER, CalendarProvider.GOOGLE);
        assertThatThrownBy(() -> complete.execute(new CompleteCalendarConnectionCommand(CalendarProvider.GOOGLE, again, "codigo")))
                .isInstanceOf(CalendarAccountAlreadyConnectedException.class);

        account.failSync(SyncFailure.AUTHORIZATION_LOST);
        when(google.connect("codigo")).thenReturn(new ExternalCalendarPort.Connection(TOKENS, "otra@example.com"));
        CalendarSyncAccount reconnected = complete.execute(new CompleteCalendarConnectionCommand(CalendarProvider.GOOGLE,
                authorize.execute(PROMOTER, CalendarProvider.GOOGLE), "codigo"));
        assertThat(reconnected.getId()).isEqualTo(account.getId());
        verify(mappings).deleteByAccount(account.getId());
    }

    @Test
    void connect_conElStateDeOtroProveedor_oSinConfigurar_falla() {
        CalendarOAuthStates states = new CalendarOAuthStates();
        String state = states.issue(OWNER, CalendarProvider.GOOGLE);
        assertThatThrownBy(() -> states.consume(state, CalendarProvider.OUTLOOK)).isInstanceOf(InvalidOAuthStateException.class);
        assertThatThrownBy(() -> states.consume(null, CalendarProvider.OUTLOOK)).isInstanceOf(InvalidOAuthStateException.class);
        assertThatThrownBy(() -> providers.get(CalendarProvider.OUTLOOK)).isInstanceOf(UnsupportedCalendarProviderException.class);
        when(google.isConfigured()).thenReturn(false);
        assertThatThrownBy(() -> providers.get(CalendarProvider.GOOGLE)).isInstanceOf(UnsupportedCalendarProviderException.class);
        assertThatThrownBy(() -> CalendarProvider.parse("yahoo")).isInstanceOf(UnsupportedCalendarProviderException.class);
    }

    @Test
    @DisplayName("Desconectar vale aunque el proveedor no conteste")
    void disconnect_aunqueElProveedorFalle() {
        CalendarSyncAccount account = account(TOKENS);
        account.watchThrough(new WatchChannel("c", "r", SOON));
        doThrow(new CalendarProviderFailedException(CalendarProvider.GOOGLE, "500")).when(google).stopWatching(any(), any());
        var service = new DisconnectCalendarService(helper, providers);
        // El repositorio en memoria devuelve la misma instancia: se guarda una copia de lo que había
        when(accounts.findById(account.getId())).thenReturn(Optional.of(CalendarSyncAccount.reconstitute().id(account.getId()).promoterId(OWNER)
                .provider(CalendarProvider.GOOGLE).tokens(TOKENS).watchChannel(account.getWatchChannel()).build()));
        service.execute(account.getId().value(), PROMOTER);
        assertThat(account.getStatus()).isEqualTo(SyncStatus.DISCONNECTED);
        verify(google).stopWatching(any(), any());
    }

    @Test
    void renewWatches_abreElNuevoYCierraElViejo() {
        CalendarSyncAccount expiring = account(TOKENS);
        WatchChannel old = new WatchChannel("viejo", "r", Instant.now().plusSeconds(60));
        expiring.watchThrough(old);
        CalendarSyncAccount healthy = account(TOKENS);
        healthy.watchThrough(new WatchChannel("sano", "r", SOON));
        WatchChannel renewed = new WatchChannel("nuevo", "r", SOON);
        when(google.watch(TOKENS, "secreto")).thenReturn(renewed);
        // Una copia: la de verdad cambia mientras se renueva
        when(accounts.findById(expiring.getId())).thenReturn(Optional.of(CalendarSyncAccount.reconstitute().id(expiring.getId()).promoterId(OWNER)
                .provider(CalendarProvider.GOOGLE).status(SyncStatus.CONNECTED).tokens(TOKENS).clientStateSecret("secreto").watchChannel(old).build()));

        new RenewCalendarWatchesService(accounts, helper, providers).execute();

        assertThat(expiring.getWatchChannel()).isEqualTo(renewed);
        assertThat(healthy.getWatchChannel().id()).isEqualTo("sano");
        verify(google).stopWatching(TOKENS, old);
    }

    @Test
    void renewWatches_siUnaFalla_sigueConLasDemas() {
        account(TOKENS);
        account(TOKENS);
        account(TOKENS);
        when(google.watch(any(), any())).thenThrow(new CalendarProviderFailedException(CalendarProvider.GOOGLE, "500"))
                .thenThrow(new IllegalStateException("inesperado")).thenReturn(new WatchChannel("c", null, SOON));
        new RenewCalendarWatchesService(accounts, helper, providers).execute();
        assertThat(stored.values().stream().filter(account -> account.getWatchChannel() != null)).hasSize(1);
    }

    @Test
    void webhook_conElSecretoDeLaCuenta_sincroniza() {
        CalendarSyncAccount account = account(TOKENS);
        CalendarSyncLauncher launcher = mock(CalendarSyncLauncher.class);
        when(accounts.findByWatchChannel(CalendarProvider.GOOGLE, "canal")).thenReturn(Optional.of(account));
        var service = new HandleCalendarWebhookService(accounts, launcher);
        for (String[] wrong : new String[][] {{"canal", "otro"}, {"canal", null}, {"desconocido", "secreto"}}) {
            var command = new HandleCalendarWebhookCommand(CalendarProvider.GOOGLE, wrong[0], wrong[1]);
            assertThatThrownBy(() -> service.execute(command)).isInstanceOf(InvalidWebhookCredentialsException.class);
        }
        verifyNoInteractions(launcher);
        service.execute(new HandleCalendarWebhookCommand(CalendarProvider.GOOGLE, "canal", "secreto"));
        verify(launcher).launch(account);
        when(accounts.findByPromoter(OWNER)).thenReturn(List.of(account));
        assertThat(new ListCalendarAccountsService(accounts).execute(PROMOTER)).containsExactly(account);
    }
}
