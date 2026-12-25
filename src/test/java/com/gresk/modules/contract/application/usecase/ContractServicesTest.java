package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.agenda.api.AgendaApi;
import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.contract.api.ContractView;
import com.gresk.modules.contract.api.EventContractView;
import com.gresk.modules.contract.api.event.ContractSignedEvent;
import com.gresk.modules.contract.application.command.CreateContractCommand;
import com.gresk.modules.contract.application.command.UpdateContractCommand;
import com.gresk.modules.contract.application.port.in.SignedPdfUseCase;
import com.gresk.modules.contract.domain.exception.ContractEventNotOwnedException;
import com.gresk.modules.contract.domain.exception.ContractLinkNotOwnedException;
import com.gresk.modules.contract.domain.exception.ContractNotFoundException;
import com.gresk.modules.contract.domain.exception.ContractShowNotOwnedException;
import com.gresk.modules.contract.domain.exception.InvalidContractStatusTransitionException;
import com.gresk.modules.contract.domain.exception.InvalidLinkRequestException;
import com.gresk.modules.contract.domain.model.AuditTrailEntry;
import com.gresk.modules.contract.domain.model.ClauseTemplate;
import com.gresk.modules.contract.domain.model.ClauseTemplateId;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.ContractStatus;
import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.modules.contract.domain.model.ContractVersion;
import com.gresk.modules.contract.domain.model.ContractVersionStatus;
import com.gresk.modules.contract.domain.model.Contracts;
import com.gresk.modules.contract.domain.model.valueobject.AuditAction;
import com.gresk.modules.contract.domain.model.valueobject.ClauseCategory;
import com.gresk.modules.contract.domain.model.valueobject.ClauseContent;
import com.gresk.modules.contract.domain.model.valueobject.CompanyBranding;
import com.gresk.modules.contract.domain.model.valueobject.ContractClause;
import com.gresk.modules.contract.domain.model.valueobject.ContractLayout;
import com.gresk.modules.contract.domain.model.valueobject.ContractLinks;
import com.gresk.modules.contract.domain.model.valueobject.ContractParty;
import com.gresk.modules.contract.domain.model.valueobject.ContractTerms;
import com.gresk.modules.contract.domain.model.valueobject.Counterparty;
import com.gresk.modules.contract.domain.model.valueobject.Logo;
import com.gresk.modules.contract.domain.model.valueobject.LogoPosition;
import com.gresk.modules.contract.domain.service.ContractHistory;
import com.gresk.modules.contract.domain.service.ContractTemplateFactory;
import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.rider.api.RiderApi;
import com.gresk.modules.show.api.ShowApi;
import com.gresk.modules.show.api.ShowView;
import com.gresk.shared.domain.LinkStatus;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.port.out.UserTurnPort;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Year;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Crear, editar, firmar, asignar y consultar contratos. */
class ContractServicesTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID OTHER = UUID.randomUUID();
    private static final UUID EVENT = UUID.randomUUID();
    private static final UUID SHOW = UUID.randomUUID();
    private static final UUID ARTIST = UUID.randomUUID();
    private static final UUID RIDER = UUID.randomUUID();
    private static final PageQuery PAGE = PageQuery.first(20);

    private final InMemoryContracts contracts = new InMemoryContracts();
    private final InMemoryVersions versions = new InMemoryVersions();
    private final InMemoryTrail trail = new InMemoryTrail();
    private final InMemoryClauses clauses = new InMemoryClauses();
    private final InMemoryCompanies companies = new InMemoryCompanies();
    private final ArtistApi artists = mock(ArtistApi.class);
    private final RiderApi riders = mock(RiderApi.class);
    private final EventApi events = mock(EventApi.class);
    private final ShowApi shows = mock(ShowApi.class);
    private final UserTurnPort turns = mock(UserTurnPort.class);
    private final ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);

    private final ContractHistory history = new ContractHistory(trail);
    private final OwnedContracts owned = new OwnedContracts(contracts);
    private final ContractLinkGuard guard = new ContractLinkGuard(artists, riders, events, shows, companies);
    private final ContractNumbers numbers = new ContractNumbers(contracts, turns);
    private final ContractVersions saveVersions = new ContractVersions(versions);
    private final CreateContractService create = new CreateContractService(contracts, companies, new ContractTemplateFactory(clauses), numbers, guard, history);
    private final UpdateContractService update = new UpdateContractService(owned, guard);
    private final AssignContractService assign = new AssignContractService(owned, guard);
    private final SendContractService send = new SendContractService(owned, history);
    private final SignContractService sign = new SignContractService(owned, history, publisher);
    private final Contract contract = contracts.save(Contracts.draft(PROMOTER));
    private final UUID id = contract.getId().value();

    private static UpdateContractCommand change(UUID contractId, UUID eventId, UUID artistId, UUID riderId, ContractLayout layout) {
        return new UpdateContractCommand(contractId, PROMOTER, null, null, null, null, null, null, null, null, eventId, artistId, riderId, layout);
    }

    private static CreateContractCommand creation(boolean withClauses, UUID eventId, UUID artistId) {
        return new CreateContractCommand(PROMOTER, ContractType.PERFORMANCE, Contracts.PROMOTER, withClauses, eventId, artistId);
    }

    private void own(UUID eventId, UUID showId) {
        when(events.isOwnedBy(eventId, PROMOTER)).thenReturn(true);
        when(shows.findByEvent(eventId, PROMOTER)).thenReturn(Optional.of(new ShowView(showId, "Bolo", eventId)));
        when(shows.find(showId, PROMOTER)).thenReturn(Optional.of(new ShowView(showId, "Bolo", eventId)));
    }

    @Test
    void crear_ponerNumeroMarcaYClausulas() {
        companies.saveBranding(PromoterId.of(PROMOTER), new CompanyBranding(null, "#FF3B00", "Pie"));
        for (String title : List.of("Objeto", "Pago")) {
            clauses.save(ClauseTemplate.reconstitute(ClauseTemplateId.generate(), null, title,
                    new ClauseContent(ClauseCategory.CUSTOM, title, "Texto", List.of(ContractType.PERFORMANCE), null), 1, true));
        }
        own(EVENT, SHOW);
        when(artists.isOwnedBy(ARTIST, PROMOTER)).thenReturn(true);
        int year = Year.now(ZoneId.of("Europe/Madrid")).getValue();

        Contract created = create.execute(creation(true, EVENT, ARTIST));
        assertThat(created.getReferenceNumber()).startsWith("GRK-" + year);
        assertThat(created.getTerms().partyA()).isEqualTo(Contracts.PROMOTER);
        assertThat(created.getTerms().clauses()).containsExactly(new ContractClause(1, "Objeto", "Texto"), new ContractClause(2, "Pago", "Texto"));
        assertThat(created.getLayout().accentColor()).isEqualTo("#FF3B00");
        assertThat(created.getLinks()).isEqualTo(new ContractLinks(SHOW, EVENT, LinkStatus.LINKED, ARTIST, null));
        assertThat(trail.actions(created)).containsExactly(AuditAction.CREATED);

        Contract blank = create.execute(creation(false, null, null));
        assertThat(blank.getTerms().clauses()).isEmpty();
        assertThat(blank.getLinks()).isEqualTo(ContractLinks.none());
        assertThat(blank.getReferenceNumber()).isGreaterThan(created.getReferenceNumber());
        verify(turns, times(2)).take("contract-number", UserId.of(PROMOTER));
    }

    @Test
    void loQueEsDeOtraPromotora_noSeVincula_yNoSeGuardaNada() {
        assertThatThrownBy(() -> create.execute(creation(true, EVENT, null))).isInstanceOf(ContractEventNotOwnedException.class);
        assertThatThrownBy(() -> create.execute(creation(false, null, ARTIST))).isInstanceOf(ContractLinkNotOwnedException.class);
        assertThat(contracts.count()).isEqualTo(1);
        assertThatThrownBy(() -> update.execute(change(id, EVENT, null, null, null))).isInstanceOf(ContractEventNotOwnedException.class);
        assertThatThrownBy(() -> update.execute(change(id, null, ARTIST, null, null))).isInstanceOf(ContractLinkNotOwnedException.class);
        assertThatThrownBy(() -> update.execute(change(id, null, null, RIDER, null))).isInstanceOf(ContractLinkNotOwnedException.class);
        Logo foreign = Logo.create(PromoterId.of(OTHER), new byte[]{1}, "image/png");
        companies.save(foreign);
        ContractLayout withForeignLogo = ContractLayout.branded(CompanyBranding.none().withLogo(foreign.id()));
        assertThatThrownBy(() -> update.execute(change(id, null, null, null, withForeignLogo))).isInstanceOf(ContractLinkNotOwnedException.class);
        assertThatThrownBy(() -> assign.assign(id, PROMOTER, SHOW, false)).isInstanceOf(ContractShowNotOwnedException.class);
        assertThat(contract.getLinks()).isEqualTo(ContractLinks.none());
    }

    @Test
    void guardar_sustituyeElContenido_yConservaLoQueSeDice() {
        update.execute(change(id, null, null, null, null));
        assertThat(contract.getTerms()).isEqualTo(new ContractTerms(Contracts.PROMOTER, Contracts.AGENCY, null, null, Contracts.terms().clauses(), null, null, null));
        ContractLayout layout = new ContractLayout("Título", null, null, null, LogoPosition.NONE, null, null, false);
        ContractParty blank = new ContractParty(null, null, null, null, null, null, null, true);
        update.execute(new UpdateContractCommand(id, PROMOTER, blank, Contracts.PROMOTER, null, null, List.of(), "Madrid", "Lugo", LocalDate.EPOCH,
                null, null, null, layout));
        assertThat(contract.getTerms()).isEqualTo(new ContractTerms(null, Contracts.PROMOTER, null, null, List.of(), "Madrid", "Lugo", LocalDate.EPOCH));
        assertThat(contract.getLayout()).isEqualTo(layout);
    }

    @Test
    void unVinculoQueNoCambia_noSeVuelveAComprobar() {
        Contract old = contracts.save(Contracts.draft(PROMOTER, Contracts.empty(), new ContractLinks(SHOW, EVENT, LinkStatus.LINKED, ARTIST, RIDER)));
        update.execute(change(old.getId().value(), EVENT, ARTIST, RIDER, null));
        verifyNoInteractions(artists, riders, events, shows);
        update.execute(change(old.getId().value(), null, null, null, null));
        assertThat(old.getLinks()).isEqualTo(new ContractLinks(SHOW, EVENT, LinkStatus.LINKED, null, null));
    }

    @Test
    void asignar_aUnaProduccionALosGeneralesOaNinguna() {
        own(EVENT, SHOW);
        contract.send();
        assertThat(assign.assign(id, PROMOTER, SHOW, false).getLinks()).isEqualTo(new ContractLinks(SHOW, EVENT, LinkStatus.LINKED, null, null));
        assertThat(assign.assign(id, PROMOTER, null, true).getLinks().status()).isEqualTo(LinkStatus.GENERAL);
        assertThat(assign.unassign(id, PROMOTER).getLinks()).isEqualTo(ContractLinks.none());
        assertThatThrownBy(() -> assign.assign(id, PROMOTER, null, false)).isInstanceOf(InvalidLinkRequestException.class);
        assertThatThrownBy(() -> assign.assign(id, PROMOTER, SHOW, true)).isInstanceOf(InvalidLinkRequestException.class);

        UUID loose = UUID.randomUUID();
        when(events.isOwnedBy(loose, PROMOTER)).thenReturn(true);
        when(shows.findByEvent(loose, PROMOTER)).thenReturn(Optional.empty());
        assertThat(create.execute(creation(false, loose, null)).getLinks()).isEqualTo(ContractLinks.none().toEvent(loose));
    }

    @Test
    void firmar_loAnotaYAvisa() {
        own(EVENT, SHOW);
        assign.assign(id, PROMOTER, SHOW, false);
        assertThatThrownBy(() -> sign.execute(id, PROMOTER)).isInstanceOf(InvalidContractStatusTransitionException.class);
        verifyNoInteractions(publisher);
        send.execute(id, PROMOTER);
        sign.execute(id, PROMOTER);
        new ArchiveContractService(owned, history).execute(id, PROMOTER);
        assertThat(trail.actions(contract)).containsExactly(AuditAction.MARKED_SENT, AuditAction.SIGNED, AuditAction.ARCHIVED);
        verify(publisher).publishEvent(new ContractSignedEvent(id, PROMOTER, "PERFORMANCE", EVENT, "GRK-2026-001", "Agencia Sur", new BigDecimal("1500.50"), "EUR"));

        Contract empty = contracts.save(Contracts.draft(PROMOTER, Contracts.empty(), ContractLinks.none()));
        send.execute(empty.getId().value(), PROMOTER);
        sign.execute(empty.getId().value(), PROMOTER);
        verify(publisher).publishEvent(new ContractSignedEvent(empty.getId().value(), PROMOTER, "PERFORMANCE", null, "GRK-2026-001", null, null, null));
    }

    @Test
    void volverABorrador_guardaAntesLoQueSeEnvio() {
        SaveContractVersionService save = new SaveContractVersionService(owned, contracts, saveVersions, history);
        save.execute(id, PROMOTER, "Primera");
        send.execute(id, PROMOTER);
        Contract reopened = new ReopenContractService(owned, saveVersions, history).execute(id, PROMOTER);
        assertThat(reopened.getStatus()).isEqualTo(ContractStatus.DRAFT);
        assertThat(reopened.getVersionNumber()).isEqualTo(3);
        List<ContractVersion> saved = new ListContractVersionsService(owned, versions).execute(id, PROMOTER, PAGE).content();
        assertThat(saved).extracting(ContractVersion::getChangeSummary).containsExactly("Enviado, antes de volver a borrador", "Primera");
        assertThat(saved).extracting(ContractVersion::getStatus).containsExactly(ContractVersionStatus.CURRENT, ContractVersionStatus.SUPERSEDED);
        assertThat(new GetContractAuditTrailService(owned, trail).execute(id, PROMOTER, PAGE).content()).extracting(AuditTrailEntry::action)
                .containsExactly(AuditAction.REOPENED, AuditAction.MARKED_SENT, AuditAction.VERSION_CREATED);
    }

    @Test
    void copiarYCancelar() {
        Contract copy = new CloneContractService(owned, contracts, numbers, history).execute(id, PROMOTER);
        assertThat(copy.getTerms()).isEqualTo(contract.getTerms());
        assertThat(trail.actions(copy)).containsExactly(AuditAction.CLONED);
        new CancelContractService(owned, history).execute(id, PROMOTER);
        assertThat(contract.getStatus()).isEqualTo(ContractStatus.CANCELLED);
        assertThat(copy.getStatus()).isEqualTo(ContractStatus.DRAFT);
        ListContractsService list = new ListContractsService(contracts);
        assertThat(list.execute(PROMOTER, ContractStatus.CANCELLED, null, PAGE).content()).containsExactly(contract);
        assertThat(list.execute(OTHER, null, null, PAGE).content()).isEmpty();
        assertThat(new ListCounterpartiesService(contracts).execute(PROMOTER, PAGE).content()).extracting(Counterparty::party).contains(Contracts.AGENCY);
    }

    @Test
    void conUnContratoAjeno_todoRespondeQueNoExiste() {
        List<Runnable> calls = List.of(
                () -> new GetContractService(owned).execute(id, OTHER),
                () -> send.execute(id, OTHER),
                () -> sign.execute(id, OTHER),
                () -> assign.unassign(id, OTHER),
                () -> new CancelContractService(owned, history).execute(id, OTHER),
                () -> new CloneContractService(owned, contracts, numbers, history).execute(id, OTHER),
                () -> new SaveContractVersionService(owned, contracts, saveVersions, history).execute(id, OTHER, null),
                () -> new ListContractVersionsService(owned, versions).execute(id, OTHER, PAGE),
                () -> new GetContractAuditTrailService(owned, trail).execute(id, OTHER, PAGE));
        assertThat(calls).allSatisfy(call -> assertThatThrownBy(call::run).isInstanceOf(ContractNotFoundException.class));
        assertThat(trail.actions(contract)).isEmpty();
    }

    @Test
    void paraOtrosModulos_elContratoPrincipalEsElFirmado() {
        SignedPdfUseCase pdf = mock(SignedPdfUseCase.class);
        when(pdf.downloadUrl(id, PROMOTER)).thenReturn("https://s3.test/x");
        ContractApiService api = new ContractApiService(contracts, owned, pdf);
        ContractLinks links = ContractLinks.none().toEvent(EVENT);
        Contract signed = contracts.save(Contracts.draft(PROMOTER, Contracts.terms(), links));
        signed.send();
        signed.sign();
        Contract later = contracts.save(Contracts.draft(PROMOTER, Contracts.empty(), links));

        assertThat(api.findMainByEvent(List.of(EVENT))).containsExactly(
                Map.entry(EVENT, new EventContractView(signed.getId().value(), "SIGNED", new BigDecimal("1500.50"), "EUR")));
        assertThat(api.findMainByEvent(List.of())).isEmpty();
        assertThat(api.getOwned(signed.getId().value(), PROMOTER)).isEqualTo(new ContractView(signed.getId().value(), true, EVENT,
                new BigDecimal("1500.50"), "EUR", new ContractView.Artist("Agencia Sur", "X9", "FR", false)));
        assertThat(api.getOwned(later.getId().value(), PROMOTER)).isEqualTo(new ContractView(later.getId().value(), false, EVENT, null, null,
                new ContractView.Artist(null, null, null, true)));
        assertThat(api.getSignedPdfUrl(id, PROMOTER)).isEqualTo("https://s3.test/x");
        assertThatThrownBy(() -> api.getOwned(id, OTHER)).isInstanceOf(ContractNotFoundException.class);
    }

    @Test
    void enLaAgenda_soloSeApuntanLasActuacionesConEvento() {
        AgendaApi agenda = mock(AgendaApi.class);
        NoteSignatureInAgendaService note = new NoteSignatureInAgendaService(agenda);
        note.execute(new ContractSignedEvent(id, PROMOTER, "TICKETING", EVENT, "GRK-1", null, null, null));
        note.execute(new ContractSignedEvent(id, PROMOTER, "PERFORMANCE", null, "GRK-1", null, null, null));
        verifyNoInteractions(agenda);
        note.execute(new ContractSignedEvent(id, PROMOTER, "PERFORMANCE", EVENT, "GRK-1", null, null, null));
        note.execute(new ContractSignedEvent(id, PROMOTER, "PERFORMANCE", EVENT, "GRK-2", "Agencia", new BigDecimal("900"), "USD"));
        verify(agenda).addTask(argThat(task -> task.title().equals("Contrato firmado: GRK-1") && task.description().equals("Contrato de actuación firmado")));
        verify(agenda).addTask(argThat(task -> task.title().endsWith("GRK-2") && task.description().contains(" con Agencia. Caché: 900,00")
                && task.description().endsWith("US$") && task.promoterId().equals(PROMOTER)));
    }
}
