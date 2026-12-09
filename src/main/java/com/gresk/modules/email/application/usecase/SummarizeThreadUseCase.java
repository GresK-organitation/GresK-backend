package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.domain.exception.NegotiationFailedException;
import com.gresk.modules.email.domain.model.*;
import com.gresk.modules.email.domain.port.out.EmailMessageRepositoryPort;
import com.gresk.modules.email.domain.port.out.NegotiationRepositoryPort;
import com.gresk.modules.email.domain.port.out.NegotiationSummarizerPort;
import com.gresk.modules.email.domain.port.out.NegotiationSummarizerPort.Analysis;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Mantiene el estado de la negociación de un hilo: resumen, condiciones vigentes, cambios y puntos
 * abiertos. Se recalcula sobre los últimos mensajes del hilo (recibidos y enviados) contrastando con
 * el estado anterior para detectar cambios ("la sala sube de 2.000 a 2.400 €").
 *
 * <p>Para contener el coste, el refresco automático solo actúa si el hilo tiene al menos dos
 * mensajes o está vinculado a una producción, y se salta si el estado ya incluye el último mensaje.
 * El refresco manual ({@code force}) siempre recalcula.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class SummarizeThreadUseCase {

    /** Cuántos mensajes recientes y cuántos caracteres de cada uno se envían a la IA. */
    static final int MAX_MESSAGES      = 15;
    static final int MAX_BODY_CHARS    = 3000;

    private final EmailMessageRepositoryPort emailRepository;
    private final NegotiationRepositoryPort  negotiationRepository;
    private final NegotiationSummarizerPort  summarizer;

    public Optional<ThreadNegotiation> execute(UUID promoterId, String threadId, boolean force) {
        PromoterId promoter = PromoterId.of(promoterId);
        List<EmailMessage> thread = emailRepository.findByThread(promoter, threadId);
        if (thread.isEmpty()) return Optional.empty();

        EmailMessage latest = thread.get(thread.size() - 1);
        Optional<ThreadNegotiation> existing = negotiationRepository.findByThread(promoter, threadId);

        if (!force) {
            boolean linked = thread.stream().anyMatch(m -> m.getShowId() != null || m.getEventId() != null);
            if (thread.size() < 2 && !linked) return existing;
            if (existing.isPresent() && existing.get().isUpToDateWith(latest.getId().value())) return existing;
        }

        List<EmailMessage> window = thread.size() > MAX_MESSAGES
                ? thread.subList(thread.size() - MAX_MESSAGES, thread.size()) : thread;
        List<NegotiationSummarizerPort.Message> messages = new ArrayList<>();
        for (int i = 0; i < window.size(); i++) {
            EmailMessage m = window.get(i);
            messages.add(new NegotiationSummarizerPort.Message(i + 1, m.isOutbound(),
                    m.getFromName() != null ? m.getFromName() : m.getFromAddress(),
                    m.getReceivedAt(), cleanBody(m.getBodyText())));
        }

        String subject = thread.get(0).getSubject();
        ThreadNegotiation negotiation = existing.orElseGet(() -> ThreadNegotiation.start(promoter, threadId, subject));

        Analysis analysis;
        try {
            analysis = summarizer.summarize(new NegotiationSummarizerPort.Input(
                    subject, existing.orElse(null), messages));
        } catch (Exception e) {
            throw new NegotiationFailedException("No se pudo generar el resumen de la negociación", e);
        }

        negotiation.apply(
                analysis.summary(), analysis.status(),
                analysis.terms().stream().map(t -> toTerm(t, window)).toList(),
                analysis.changes().stream().map(c -> toChange(c, window)).toList(),
                analysis.openPoints(),
                thread.size(), latest.getId().value(), latest.getReceivedAt());
        return Optional.of(negotiationRepository.save(negotiation));
    }

    private static NegotiationTerm toTerm(NegotiationSummarizerPort.Term t, List<EmailMessage> window) {
        EmailMessage source = at(window, t.messageIndex());
        return new NegotiationTerm(t.key(), t.label(), t.value(), t.status(), t.proposedBy(),
                source != null ? source.getId().value() : null,
                source != null ? source.getReceivedAt() : null);
    }

    private static NegotiationChange toChange(NegotiationSummarizerPort.Change c, List<EmailMessage> window) {
        EmailMessage source = at(window, c.messageIndex());
        return new NegotiationChange(c.termKey(), c.label(), c.from(), c.to(),
                source != null ? source.getId().value() : null,
                source != null ? source.getReceivedAt() : null, c.note());
    }

    /** Mensaje por posición 1..n; null si el modelo indicó una posición inexistente. */
    private static EmailMessage at(List<EmailMessage> window, int index) {
        return index >= 1 && index <= window.size() ? window.get(index - 1) : null;
    }

    /** Quita el texto citado de respuestas anteriores (líneas con ">") y acota la longitud. */
    static String cleanBody(String body) {
        if (body == null) return "";
        StringBuilder sb = new StringBuilder();
        for (String line : body.split("\\R")) {
            if (!line.stripLeading().startsWith(">")) sb.append(line).append('\n');
        }
        String text = sb.toString().strip();
        return text.length() <= MAX_BODY_CHARS ? text : text.substring(0, MAX_BODY_CHARS) + "\n[...]";
    }
}
