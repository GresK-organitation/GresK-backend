package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.EmailFixtures;
import com.gresk.modules.email.domain.exception.AiLimitReachedException;
import com.gresk.modules.email.domain.exception.InvalidEmailStateException;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.ThreadNegotiation;
import com.gresk.modules.email.domain.model.valueobject.AiAnswer;
import com.gresk.modules.email.domain.model.valueobject.NegotiationStatus;
import com.gresk.modules.email.domain.model.valueobject.NegotiationTerm;
import com.gresk.modules.email.domain.port.out.NegotiationSummarizerPort.Analysis;
import com.gresk.modules.email.domain.port.out.NegotiationSummarizerPort;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class SummarizeThreadServiceTest {

    private static final UUID PROMOTER = EmailFixtures.PROMOTER.value();

    private final InMemoryEmail module = new InMemoryEmail();
    private final SummarizeThreadService service = new SummarizeThreadService(module.ownedEmails, module.emails, module.negotiationRepository(),
            module.summarizer, module.budget, module.turns, module.transaction);

    @Test
    void unPrimerMensajeSueltoNoSeResume() {
        service.refreshIfNeeded(PROMOTER, "thread-1");
        module.emails.save(EmailFixtures.received("Alquiler", "2.000"));
        service.refreshIfNeeded(PROMOTER, "thread-1");
        verifyNoInteractions(module.summarizer);
    }

    @Test
    void cadaMensajeSeResumeUnaVezConLoQueYaSeSabia() {
        answers(term(1), term(9));
        EmailMessage first = module.emails.save(EmailFixtures.received("Alquiler", "Son 2.000"));
        module.emails.save(EmailFixtures.received("Re: Alquiler", "Vale\n> Son 2.000\n" + "x".repeat(4000)));

        service.refreshIfNeeded(PROMOTER, "thread-1");
        service.refreshIfNeeded(PROMOTER, "thread-1");

        assertThat(sent().messages().getLast().body()).startsWith("Vale").doesNotContain("> Son").endsWith("[...]");
        ThreadNegotiation negotiation = module.negotiations.getFirst();
        assertThat(negotiation.getSubject()).isEqualTo("Alquiler");
        assertThat(negotiation.getTerms()).extracting(NegotiationTerm::sourceEmailId).containsExactly(first.getId().value(), null);
        assertThat(negotiation.getChanges()).hasSize(1);
        assertThat(module.tokensUsed.values()).containsExactly(50L);
    }

    @Test
    void pedirloAManoRepiteElAnalisisPeroRespetaElLimite() {
        answers(term(1));
        EmailMessage email = module.emails.save(EmailFixtures.received("Alquiler", null));
        assertThat(service.refresh(email.getId().value(), PROMOTER).getMessageCount()).isEqualTo(1);

        module.tokensUsed.put(LocalDate.now(AiBudget.ZONE), 1000L);
        assertThatThrownBy(() -> service.refresh(email.getId().value(), PROMOTER)).isInstanceOf(AiLimitReachedException.class);
        UUID alone = module.emails.save(EmailFixtures.received(null, "Hola", "")).getId().value();
        assertThatThrownBy(() -> service.refresh(alone, PROMOTER)).isInstanceOf(InvalidEmailStateException.class);
    }

    private void answers(NegotiationSummarizerPort.Term... terms) {
        when(module.summarizer.summarize(any())).thenReturn(new AiAnswer<>(new Analysis("Sube", NegotiationStatus.OPEN, List.of(terms),
                List.of(new NegotiationSummarizerPort.Change("alquiler", "Alquiler", "1.800", "2.000", 1, null)), List.of("Contestar")), 50));
    }

    private NegotiationSummarizerPort.Input sent() {
        ArgumentCaptor<NegotiationSummarizerPort.Input> input = ArgumentCaptor.forClass(NegotiationSummarizerPort.Input.class);
        verify(module.summarizer, times(1)).summarize(input.capture());
        return input.getValue();
    }

    private static NegotiationSummarizerPort.Term term(int message) {
        return new NegotiationSummarizerPort.Term("alquiler", "Alquiler", "2.000", "PROPOSED", null, message);
    }
}
