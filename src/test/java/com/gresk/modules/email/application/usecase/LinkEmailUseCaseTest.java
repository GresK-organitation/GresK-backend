package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.domain.exception.EventNotOwnedException;
import com.gresk.modules.email.domain.exception.InvalidLinkRequestException;
import com.gresk.modules.email.domain.exception.ShowNotOwnedException;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.port.out.EmailMessageRepositoryPort;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.shared.domain.LinkStatus;
import com.gresk.shared.domain.port.out.ShowEventLookupPort;
import com.gresk.shared.domain.port.out.ShowEventLookupPort.ShowRef;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class LinkEmailUseCaseTest {

    private final UUID promoter = UUID.randomUUID();
    private final UUID showId = UUID.randomUUID();
    private final UUID eventId = UUID.randomUUID();

    private EmailMessageRepositoryPort repository;
    private GetEmailDetailUseCase getEmailDetail;
    private ShowEventLookupPort lookup;
    private EmailMessage email;
    private LinkEmailUseCase useCase;

    @BeforeEach
    void setUp() {
        repository = mock(EmailMessageRepositoryPort.class);
        getEmailDetail = mock(GetEmailDetailUseCase.class);
        lookup = mock(ShowEventLookupPort.class);
        email = EmailMessage.receive(PromoterId.of(promoter), "ext-1", "thread-1", "a@b.com", "Ana",
                List.of("me@x.com"), "Asunto", "Cuerpo", null, null, Instant.now());
        when(getEmailDetail.execute(any(), any())).thenReturn(email);
        when(repository.save(any(EmailMessage.class))).thenAnswer(inv -> inv.getArgument(0));
        useCase = new LinkEmailUseCase(repository, getEmailDetail, lookup);
    }

    @Test
    void unEmailNuevoEmpiezaSinAsignar() {
        assertEquals(LinkStatus.UNASSIGNED, email.getLinkStatus());
    }

    @Test
    void vincularAUnaProduccionGuardaShowYSuEvento() {
        when(lookup.findShow(showId, promoter)).thenReturn(Optional.of(new ShowRef(showId, "Trap", eventId)));

        var result = useCase.execute(UUID.randomUUID(), promoter, null, showId, false);

        assertEquals(showId, result.getShowId());
        assertEquals(eventId, result.getEventId());
        assertEquals(LinkStatus.LINKED, result.getLinkStatus());
    }

    @Test
    void vincularAUnaProduccionEnBorradorSinFichaDejaElEventoVacio() {
        when(lookup.findShow(showId, promoter)).thenReturn(Optional.of(new ShowRef(showId, "Trap", null)));

        var result = useCase.execute(UUID.randomUUID(), promoter, null, showId, false);

        assertEquals(showId, result.getShowId());
        assertNull(result.getEventId());
        assertEquals(LinkStatus.LINKED, result.getLinkStatus());
    }

    @Test
    void vincularAUnEventoQueCuelgaDeUnaProduccionRellenaLaProduccion() {
        when(lookup.eventBelongsTo(eventId, promoter)).thenReturn(true);
        when(lookup.findShowByEvent(eventId, promoter)).thenReturn(Optional.of(new ShowRef(showId, "Trap", eventId)));

        var result = useCase.execute(UUID.randomUUID(), promoter, eventId, null, false);

        assertEquals(showId, result.getShowId());
        assertEquals(eventId, result.getEventId());
    }

    @Test
    void marcarGeneralLimpiaVinculosYSaleDeLaCola() {
        email.linkToEvent(eventId);

        var result = useCase.execute(UUID.randomUUID(), promoter, null, null, true);

        assertEquals(LinkStatus.GENERAL, result.getLinkStatus());
        assertNull(result.getEventId());
        assertNull(result.getShowId());
    }

    @Test
    void desvincularVuelveALaCola() {
        email.markGeneral();

        var result = useCase.unlink(UUID.randomUUID(), promoter);

        assertEquals(LinkStatus.UNASSIGNED, result.getLinkStatus());
    }

    @Test
    void produccionAjenaSeRechazaSinGuardar() {
        when(lookup.findShow(showId, promoter)).thenReturn(Optional.empty());

        assertThrows(ShowNotOwnedException.class, () -> useCase.execute(UUID.randomUUID(), promoter, null, showId, false));
        verify(repository, never()).save(any());
    }

    @Test
    void eventoAjenoSeRechazaSinGuardar() {
        when(lookup.eventBelongsTo(eventId, promoter)).thenReturn(false);

        assertThrows(EventNotOwnedException.class, () -> useCase.execute(UUID.randomUUID(), promoter, eventId, null, false));
        verify(repository, never()).save(any());
    }

    @Test
    void hayQueIndicarExactamenteUnaOpcion() {
        assertThrows(InvalidLinkRequestException.class, () -> useCase.execute(UUID.randomUUID(), promoter, null, null, false));
        assertThrows(InvalidLinkRequestException.class, () -> useCase.execute(UUID.randomUUID(), promoter, eventId, showId, false));
    }

    @Test
    void vincularPropagaAlRestoDelHiloSinAsignar() {
        EmailMessage mate = EmailMessage.receive(PromoterId.of(promoter), "ext-2", "thread-1", "a@b.com", "Ana",
                List.of(), "Re: Asunto", "Otra", null, null, Instant.now());
        when(lookup.findShow(showId, promoter)).thenReturn(Optional.of(new ShowRef(showId, "Trap", eventId)));
        when(repository.findByThread(PromoterId.of(promoter), "thread-1")).thenReturn(List.of(email, mate));

        useCase.execute(UUID.randomUUID(), promoter, null, showId, false);

        assertEquals(LinkStatus.LINKED, mate.getLinkStatus());
        assertEquals(showId, mate.getShowId());
        verify(repository).save(mate);
    }

    @Test
    void laPropagacionRespetaLosMensajesYaAsignadosAOtraProduccion() {
        UUID otherShow = UUID.randomUUID();
        EmailMessage mate = EmailMessage.receive(PromoterId.of(promoter), "ext-2", "thread-1", "a@b.com", "Ana",
                List.of(), "Re: Asunto", "Otra", null, null, Instant.now());
        mate.linkToShow(otherShow, null);
        when(lookup.findShow(showId, promoter)).thenReturn(Optional.of(new ShowRef(showId, "Trap", eventId)));
        when(repository.findByThread(PromoterId.of(promoter), "thread-1")).thenReturn(List.of(email, mate));

        useCase.execute(UUID.randomUUID(), promoter, null, showId, false);

        assertEquals(otherShow, mate.getShowId());
        verify(repository, never()).save(mate);
    }
}
