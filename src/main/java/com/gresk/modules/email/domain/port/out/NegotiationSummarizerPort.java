package com.gresk.modules.email.domain.port.out;

import com.gresk.modules.email.domain.model.NegotiationStatus;
import com.gresk.modules.email.domain.model.ThreadNegotiation;

import java.time.Instant;
import java.util.List;

/**
 * Resume una negociación a partir de los mensajes de un hilo y del estado anterior. Los mensajes se
 * identifican por su posición (1..n) para que el modelo pueda señalar en qué mensaje ocurre cada dato.
 */
public interface NegotiationSummarizerPort {

    Analysis summarize(Input input);

    /** @param previous estado anterior (null en el primer análisis); sirve para detectar cambios. */
    record Input(String subject, ThreadNegotiation previous, List<Message> messages) {}

    /** @param fromPromoter true si lo escribió la promotora (mensaje saliente). */
    record Message(int index, boolean fromPromoter, String sender, Instant sentAt, String body) {}

    record Analysis(String summary, NegotiationStatus status, List<Term> terms,
                    List<Change> changes, List<String> openPoints) {}

    record Term(String key, String label, String value, String status, String proposedBy, int messageIndex) {}

    record Change(String termKey, String label, String from, String to, int messageIndex, String note) {}
}
