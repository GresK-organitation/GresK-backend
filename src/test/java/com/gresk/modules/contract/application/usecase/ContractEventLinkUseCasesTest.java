package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.contract.domain.service.ContractLinkGuard;
import com.gresk.modules.contract.application.command.CreateContractFromTemplateCommand;
import com.gresk.modules.contract.domain.exception.ContractEventNotOwnedException;
import com.gresk.modules.contract.domain.exception.ContractShowNotOwnedException;
import com.gresk.shared.domain.LinkStatus;
import com.gresk.modules.contract.domain.exception.ContractNotOwnedException;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.modules.contract.domain.model.valueobject.ContractParty;
import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.show.api.ShowApi;
import com.gresk.modules.show.api.ShowView;
import com.gresk.modules.contract.domain.port.out.ContractRepositoryPort;
import com.gresk.modules.contract.domain.service.ContractTemplateFactory;
import com.gresk.shared.domain.id.PromoterId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ContractEventLinkUseCasesTest {

    private final UUID promoterUuid = UUID.randomUUID();
    private final PromoterId promoterId = PromoterId.of(promoterUuid);

    private ContractRepositoryPort repository;
    private EventApi events;
    private ShowApi shows;
    private Contract contract;

    @BeforeEach
    void setUp() {
        repository = mock(ContractRepositoryPort.class);
        events = mock(EventApi.class);
        shows = mock(ShowApi.class);
        contract = Contract.create(ContractType.PERFORMANCE, promoterId,
                new ContractParty("Barcelona Live", "B12345678", "Carrer Fake 1", "Ana Test", "Manager", "ana@test.com"),
                "GRK-2026-001");
        when(repository.findById(any())).thenReturn(Optional.of(contract));
        when(repository.save(any(Contract.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void desvincularQuitaElEventoDelContrato() {
        UUID eventId = UUID.randomUUID();
        contract.withLinkedEventId(eventId);

        Contract result = new UnlinkContractEventUseCase(repository)
                .execute(contract.getId().value().toString(), promoterUuid.toString());

        assertNull(result.getLinkedEventId());
        verify(repository).save(contract);
    }

    @Test
    void desvincularContratoAjenoEsRechazado() {
        var unlink = new UnlinkContractEventUseCase(repository);
        String contractId = contract.getId().value().toString();
        String otherPromoter = UUID.randomUUID().toString();

        assertThrows(ContractNotOwnedException.class, () -> unlink.execute(contractId, otherPromoter));
        verify(repository, never()).save(any());
    }

    private CreateContractFromTemplateCommand createCommand(UUID eventId) {
        return new CreateContractFromTemplateCommand(
                promoterUuid.toString(), ContractType.PERFORMANCE,
                "Barcelona Live", "B12345678", "Carrer Fake 1", "Ana Test", "Manager", "ana@test.com",
                eventId, null, "ES", true);
    }

    @Test
    void crearContratoConEventoAjenoSeRechazaSinGuardar() {
        UUID eventId = UUID.randomUUID();
        when(events.isOwnedBy(eventId, promoterUuid)).thenReturn(false);
        var useCase = new CreateContractFromTemplateUseCase(repository, mock(ContractTemplateFactory.class), events, shows, mock(ContractLinkGuard.class));

        assertThrows(ContractEventNotOwnedException.class, () -> useCase.execute(createCommand(eventId)));
        verify(repository, never()).save(any());
    }

    @Test
    void crearContratoConEventoPropioLoVincula() {
        UUID eventId = UUID.randomUUID();
        when(events.isOwnedBy(eventId, promoterUuid)).thenReturn(true);
        when(shows.findByEvent(eventId, promoterUuid)).thenReturn(Optional.empty());
        var factory = mock(ContractTemplateFactory.class);
        when(factory.createFromTemplate(any(), any(), any(), any())).thenReturn(contract);
        var useCase = new CreateContractFromTemplateUseCase(repository, factory, events, shows, mock(ContractLinkGuard.class));

        Contract result = useCase.execute(createCommand(eventId));

        assertEquals(eventId, result.getLinkedEventId());
    }

    @Test
    void vincularAProduccionGuardaShowYEstadoVinculado() {
        UUID showId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        when(shows.find(showId, promoterUuid)).thenReturn(Optional.of(new ShowView(showId, "Trap", eventId)));

        Contract result = new LinkContractToShowUseCase(repository, shows)
                .execute(contract.getId().value().toString(), promoterUuid.toString(), showId, false);

        assertEquals(showId, result.getLinkedShowId());
        assertEquals(eventId, result.getLinkedEventId());
        assertEquals(LinkStatus.LINKED, result.getLinkStatus());
    }

    @Test
    void vincularAProduccionAjenaSeRechaza() {
        UUID showId = UUID.randomUUID();
        when(shows.find(showId, promoterUuid)).thenReturn(Optional.empty());
        var useCase = new LinkContractToShowUseCase(repository, shows);
        String contractId = contract.getId().value().toString();

        assertThrows(ContractShowNotOwnedException.class,
                () -> useCase.execute(contractId, promoterUuid.toString(), showId, false));
        verify(repository, never()).save(any());
    }

    @Test
    void marcarGeneralYDesvincularCambianElEstado() {
        var link = new LinkContractToShowUseCase(repository, shows);
        String contractId = contract.getId().value().toString();

        assertEquals(LinkStatus.GENERAL, link.execute(contractId, promoterUuid.toString(), null, true).getLinkStatus());
        assertEquals(LinkStatus.UNASSIGNED,
                new UnlinkContractEventUseCase(repository).execute(contractId, promoterUuid.toString()).getLinkStatus());
    }

    @Test
    void sePuedeVincularUnContratoFirmadoOCanceladoSinTocarSuContenido() {
        contract.send();
        contract.cancel();
        UUID showId = UUID.randomUUID();

        contract.linkToShow(showId, null);
        assertEquals(LinkStatus.LINKED, contract.getLinkStatus());
        contract.markGeneral();
        assertEquals(LinkStatus.GENERAL, contract.getLinkStatus());
        contract.unlink();
        assertEquals(LinkStatus.UNASSIGNED, contract.getLinkStatus());
        assertThrows(RuntimeException.class, () -> contract.withLinkedEventId(UUID.randomUUID()),
                "cambiar el evento del contenido sigue exigiendo borrador");
    }
}
