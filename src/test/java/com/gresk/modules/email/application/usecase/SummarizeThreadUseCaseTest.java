package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.domain.exception.NegotiationFailedException;
import com.gresk.modules.email.domain.model.*;
import com.gresk.modules.email.domain.port.out.EmailMessageRepositoryPort;
import com.gresk.modules.email.domain.port.out.NegotiationRepositoryPort;
import com.gresk.modules.email.domain.port.out.NegotiationSummarizerPort;
import com.gresk.modules.email.domain.port.out.NegotiationSummarizerPort.Analysis;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SummarizeThreadUseCaseTest {

    private final UUID promoter = UUID.randomUUID();
    private EmailMessageRepositoryPort emails;
    private NegotiationRepositoryPort repository;
    private NegotiationSummarizerPort summarizer;
    private SummarizeThreadUseCase useCase;
    private EmailMessage first;
    private EmailMessage reply;

    @BeforeEach
    void setUp() {
        emails = mock(EmailMessageRepositoryPort.class);
        repository = mock(NegotiationRepositoryPort.class);
        summarizer = mock(NegotiationSummarizerPort.class);
        useCase = new SummarizeThreadUseCase(emails, repository, summarizer);

        first = EmailMessage.receive(PromoterId.of(promoter), "m1", "t1", "sala@apolo.demo", "Sala Apolo", List.of(),
                "Alquiler de sala", "El alquiler son 2.000 EUR.\n> cita antigua", null, null, Instant.parse("2026-11-01T10:00:00Z"));
        reply = EmailMessage.sent(PromoterId.of(promoter), "m2", "t1", "me@gmail.com", null, List.of("sala@apolo.demo"),
                "Re: Alquiler de sala", "¿Podéis bajarlo?", null, null, Instant.parse("2026-11-02T10:00:00Z"));
        when(emails.findByThread(any(), any())).thenReturn(List.of(first, reply));
        when(repository.findByThread(any(), any())).thenReturn(Optional.empty());
        when(repository.save(any(ThreadNegotiation.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private static Analysis analysis(String value, int msg) {
        return new Analysis("Resumen", NegotiationStatus.OPEN,
                List.of(new NegotiationSummarizerPort.Term("alquiler_sala", "Alquiler de sala", value, "PROPOSED", "CONTRAPARTE", msg)),
                List.of(new NegotiationSummarizerPort.Change("alquiler_sala", "Alquiler de sala", "2.000 EUR", value, msg, "Sube")),
                List.of("Responder a la sala"));
    }

    @Test
    void creaElEstadoYAsignaCadaDatoAlEmailDondeAparece() {
        when(summarizer.summarize(any())).thenReturn(analysis("2.400 EUR", 1));

        ThreadNegotiation n = useCase.execute(promoter, "t1", false).orElseThrow();

        assertEquals("Resumen", n.getSummary());
        assertEquals(NegotiationStatus.OPEN, n.getStatus());
        assertEquals(first.getId().value(), n.getTerms().get(0).sourceEmailId());
        assertEquals("2.400 EUR", n.getTerms().get(0).value());
        assertEquals(reply.getId().value(), n.getLastEmailId());
        assertEquals(2, n.getMessageCount());
        assertEquals("Alquiler de sala", n.getSubject());
    }

    @Test
    void alPrompteLeLlegaElHiloSinTextoCitadoYConLaDireccionDeCadaMensaje() {
        when(summarizer.summarize(any())).thenReturn(analysis("2.400 EUR", 1));

        useCase.execute(promoter, "t1", false);

        ArgumentCaptor<NegotiationSummarizerPort.Input> input = ArgumentCaptor.forClass(NegotiationSummarizerPort.Input.class);
        verify(summarizer).summarize(input.capture());
        assertEquals(2, input.getValue().messages().size());
        assertFalse(input.getValue().messages().get(0).body().contains("cita antigua"));
        assertFalse(input.getValue().messages().get(0).fromPromoter());
        assertTrue(input.getValue().messages().get(1).fromPromoter());
    }

    @Test
    void unHiloDeUnSoloMensajeSinVincularNoGastaIA() {
        when(emails.findByThread(any(), any())).thenReturn(List.of(first));

        assertTrue(useCase.execute(promoter, "t1", false).isEmpty());
        verifyNoInteractions(summarizer);
    }

    @Test
    void unHiloDeUnMensajeVinculadoAUnaProduccionSiSeResume() {
        first.linkToShow(UUID.randomUUID(), null);
        when(emails.findByThread(any(), any())).thenReturn(List.of(first));
        when(summarizer.summarize(any())).thenReturn(analysis("2.000 EUR", 1));

        assertTrue(useCase.execute(promoter, "t1", false).isPresent());
    }

    @Test
    void siElEstadoYaIncluyeElUltimoMensajeNoSeVuelveALlamar() {
        ThreadNegotiation existing = ThreadNegotiation.start(PromoterId.of(promoter), "t1", "Alquiler");
        existing.apply("ya", NegotiationStatus.OPEN, List.of(), List.of(), List.of(), 2,
                reply.getId().value(), reply.getReceivedAt());
        when(repository.findByThread(any(), any())).thenReturn(Optional.of(existing));

        assertSame(existing, useCase.execute(promoter, "t1", false).orElseThrow());
        verifyNoInteractions(summarizer);
    }

    @Test
    void elRefrescoManualRecalculaAunqueEsteAlDia() {
        ThreadNegotiation existing = ThreadNegotiation.start(PromoterId.of(promoter), "t1", "Alquiler");
        existing.apply("ya", NegotiationStatus.OPEN, List.of(), List.of(), List.of(), 2,
                reply.getId().value(), reply.getReceivedAt());
        when(repository.findByThread(any(), any())).thenReturn(Optional.of(existing));
        when(summarizer.summarize(any())).thenReturn(analysis("2.400 EUR", 1));

        assertEquals("Resumen", useCase.execute(promoter, "t1", true).orElseThrow().getSummary());
    }

    @Test
    void elHistorialDeCambiosAcumulaSinRepetirLosYaRegistrados() {
        when(summarizer.summarize(any())).thenReturn(analysis("2.400 EUR", 1));
        ThreadNegotiation n = useCase.execute(promoter, "t1", true).orElseThrow();
        when(repository.findByThread(any(), any())).thenReturn(Optional.of(n));

        useCase.execute(promoter, "t1", true); // mismo cambio otra vez
        when(summarizer.summarize(any())).thenReturn(analysis("2.200 EUR", 2)); // y uno nuevo
        ThreadNegotiation after = useCase.execute(promoter, "t1", true).orElseThrow();

        assertEquals(2, after.getChanges().size());
        assertEquals(List.of("2.400 EUR", "2.200 EUR"), after.getChanges().stream().map(NegotiationChange::to).toList());
    }

    @Test
    void siLaIAFallaSePropagaUnErrorDeNegociacionSinGuardar() {
        when(summarizer.summarize(any())).thenThrow(new IllegalStateException("api caída"));

        assertThrows(NegotiationFailedException.class, () -> useCase.execute(promoter, "t1", true));
        verify(repository, never()).save(any());
    }

    @Test
    void unIndiceDeMensajeInexistenteNoRompeElResumen() {
        when(summarizer.summarize(any())).thenReturn(analysis("2.400 EUR", 99));

        ThreadNegotiation n = useCase.execute(promoter, "t1", true).orElseThrow();
        assertNull(n.getTerms().get(0).sourceEmailId());
    }
}
