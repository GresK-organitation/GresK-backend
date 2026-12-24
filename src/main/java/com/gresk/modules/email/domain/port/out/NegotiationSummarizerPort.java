package com.gresk.modules.email.domain.port.out;

import com.gresk.modules.email.domain.exception.AiBadResponseException;
import com.gresk.modules.email.domain.exception.AiUnavailableException;
import com.gresk.modules.email.domain.model.valueobject.AiAnswer;
import com.gresk.modules.email.domain.model.valueobject.NegotiationStatus;
import com.gresk.modules.email.domain.model.valueobject.NegotiationTerm;

import java.time.Instant;
import java.util.List;

/** Resume una negociación. Los mensajes se identifican por su posición, de 1 a n, para poder decir en cuál aparece cada dato. */
public interface NegotiationSummarizerPort {

    /**
     * Llama a Claude: fuera de una transacción.
     *
     * @throws AiUnavailableException si no contesta
     * @throws AiBadResponseException si contesta otra cosa
     */
    AiAnswer<Analysis> summarize(Input input);

    /** @param knownTerms condiciones del resumen anterior; vacías si es el primero */
    record Input(String subject, List<NegotiationTerm> knownTerms, List<Message> messages) {}

    record Message(int index, boolean fromPromoter, Instant sentAt, String body) {}

    record Analysis(String summary, NegotiationStatus status, List<Term> terms, List<Change> changes, List<String> openPoints) {}

    record Term(String key, String label, String value, String status, String proposedBy, int messageIndex) {}

    record Change(String termKey, String label, String from, String to, int messageIndex, String note) {}
}
