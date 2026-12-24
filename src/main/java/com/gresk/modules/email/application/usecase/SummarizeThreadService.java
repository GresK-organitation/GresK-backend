package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.port.in.SummarizeThreadUseCase;
import com.gresk.modules.email.domain.exception.InvalidEmailStateException;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.ThreadNegotiation;
import com.gresk.modules.email.domain.model.valueobject.NegotiationChange;
import com.gresk.modules.email.domain.model.valueobject.NegotiationSnapshot;
import com.gresk.modules.email.domain.model.valueobject.NegotiationTerm;
import com.gresk.modules.email.domain.port.out.EmailMessageRepository;
import com.gresk.modules.email.domain.port.out.NegotiationSummarizerPort.Analysis;
import com.gresk.modules.email.domain.port.out.NegotiationSummarizerPort;
import com.gresk.modules.email.domain.port.out.ThreadNegotiationRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.port.out.UserTurnPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionOperations;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/** La IA lee los últimos mensajes y lo que ya se sabía, para detectar cambios. Se la llama sin transacción. */
@Service
@RequiredArgsConstructor
class SummarizeThreadService implements SummarizeThreadUseCase {

    static final int MAX_MESSAGES = 15;
    static final int MAX_BODY_CHARS = 3000;
    private static final String TURN = "email-negotiation";

    private final OwnedEmails owned;
    private final EmailMessageRepository emails;
    private final ThreadNegotiationRepository negotiations;
    private final NegotiationSummarizerPort summarizer;
    private final AiBudget budget;
    private final UserTurnPort turns;
    private final TransactionOperations transaction;

    @Override
    public void refreshIfNeeded(UUID promoterId, String threadId) {
        PromoterId promoter = PromoterId.of(promoterId);
        List<EmailMessage> latest = emails.findLatestInThread(promoter, threadId, MAX_MESSAGES);
        if (latest.isEmpty()) return;
        if (latest.size() < 2 && !latest.getFirst().getLink().isLinked()) return;
        boolean upToDate = negotiations.findByThread(promoter, threadId).filter(known -> known.isUpToDateWith(latest.getLast())).isPresent();
        if (!upToDate) summarize(promoter, threadId, latest);
    }

    @Override
    public ThreadNegotiation refresh(UUID emailId, UUID promoterId) {
        EmailMessage email = owned.email(emailId, promoterId);
        if (!email.isInThread()) throw new InvalidEmailStateException("Este email no pertenece a ningún hilo que resumir.");
        String threadId = email.getExternalThreadId();
        return summarize(email.getPromoterId(), threadId, emails.findLatestInThread(email.getPromoterId(), threadId, MAX_MESSAGES));
    }

    private ThreadNegotiation summarize(PromoterId promoter, String threadId, List<EmailMessage> latest) {
        PageResult<EmailMessage> thread = emails.findThreadPage(promoter, threadId, PageQuery.first(1));
        String subject = thread.content().getFirst().getContent().subject();
        List<NegotiationTerm> known = negotiations.findByThread(promoter, threadId).map(ThreadNegotiation::getTerms).orElse(List.of());

        List<NegotiationSummarizerPort.Message> messages = IntStream.range(0, latest.size()).mapToObj(i -> message(i + 1, latest.get(i))).toList();
        Analysis analysis = budget.spend(promoter, () -> summarizer.summarize(new NegotiationSummarizerPort.Input(subject, known, messages)));

        return transaction.execute(status -> {
            turns.take(TURN, UserId.of(promoter.value()));
            ThreadNegotiation negotiation = negotiations.findByThread(promoter, threadId)
                    .orElseGet(() -> ThreadNegotiation.start(promoter, threadId, subject));
            negotiation.update(snapshot(analysis, latest), latest.getLast(), (int) thread.total());
            return negotiations.save(negotiation);
        });
    }

    private static NegotiationSummarizerPort.Message message(int index, EmailMessage email) {
        return new NegotiationSummarizerPort.Message(index, email.isOutbound(), email.getReceivedAt(), withoutQuotes(email.getContent().bodyText()));
    }

    private static NegotiationSnapshot snapshot(Analysis analysis, List<EmailMessage> messages) {
        return new NegotiationSnapshot(analysis.summary(), analysis.status(),
                analysis.terms().stream().map(term -> {
                    Optional<EmailMessage> source = at(messages, term.messageIndex());
                    return new NegotiationTerm(term.key(), term.label(), term.value(), term.status(), term.proposedBy(),
                            source.map(email -> email.getId().value()).orElse(null), source.map(EmailMessage::getReceivedAt).orElse(null));
                }).toList(),
                analysis.changes().stream().map(change -> {
                    Optional<EmailMessage> source = at(messages, change.messageIndex());
                    return new NegotiationChange(change.termKey(), change.label(), change.from(), change.to(),
                            source.map(email -> email.getId().value()).orElse(null), source.map(EmailMessage::getReceivedAt).orElse(null), change.note());
                }).toList(),
                analysis.openPoints());
    }

    /** Vacío si la IA señala un mensaje que no existe. */
    private static Optional<EmailMessage> at(List<EmailMessage> messages, int index) {
        return index >= 1 && index <= messages.size() ? Optional.of(messages.get(index - 1)) : Optional.empty();
    }

    /** Sin lo que se cita de mensajes anteriores (las líneas con ">"), que ya van aparte, y recortado. */
    private static String withoutQuotes(String body) {
        if (body == null) return "";
        String own = body.lines().filter(line -> !line.stripLeading().startsWith(">")).collect(Collectors.joining("\n")).strip();
        return own.length() <= MAX_BODY_CHARS ? own : own.substring(0, MAX_BODY_CHARS) + "\n[...]";
    }
}
