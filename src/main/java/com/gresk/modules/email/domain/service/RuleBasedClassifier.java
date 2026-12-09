package com.gresk.modules.email.domain.service;

import com.gresk.modules.email.domain.model.ClassificationResult;
import com.gresk.modules.email.domain.model.EmailClassification;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.EventContext;
import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Capa 1 del pipeline híbrido: señales deterministas, coste 0.
 * Si ninguna regla alcanza confianza suficiente devuelve un resultado
 * neutro y el pipeline delega en la capa 2 (Ollama).
 *
 * <p>El texto se compara sin tildes ni mayúsculas, así que los patrones van sin tildes.
 * Liquidaciones y facturas se reconocen por el asunto o por el nombre de un adjunto (señal fuerte,
 * sirve aunque el cuerpo esté vacío); si solo aparecen en el cuerpo la confianza queda por debajo del
 * umbral y deciden las capas siguientes, porque en el cuerpo la palabra puede ser incidental.
 */
@Component
public class RuleBasedClassifier {

    /** Confianza de una pista fuerte (asunto o nombre de adjunto) y de una débil (solo el cuerpo). */
    private static final double STRONG = 0.92;
    private static final double WEAK   = 0.80;

    private static final String[] LIQUIDACION = {
            "liquidacion", "settlement", "cierre de taquilla", "cierre de caja", "recaudacion"};
    private static final String[] FACTURA = {"factura", "invoice", "albaran"};

    public ClassificationResult classify(EmailMessage msg, EventContext ctx) {

        // Hilo ya vinculado a un evento conocido → continuación de conversación
        if (ctx != null && ctx.hasActiveThread(msg.getExternalThreadId())) {
            return ClassificationResult.of(EmailClassification.CONTINUATION, 1.0);
        }

        String subject     = normalize(msg.getSubject());
        String body        = normalize(msg.getBodyText());
        String attachments = normalize(String.join(" ", msg.getAttachmentNames()));
        String strongText  = subject + " " + attachments;

        // Documentos económicos con pista fuerte: asunto o nombre del adjunto
        if (containsAny(strongText, LIQUIDACION)) {
            return ClassificationResult.of(EmailClassification.LIQUIDACION, STRONG);
        }
        if (containsAny(strongText, FACTURA)) {
            return ClassificationResult.of(EmailClassification.FACTURA, STRONG);
        }

        // Patrones de rider
        if (matches(subject, body, "rider", "backline", "pa system", "monitor", "soundcheck")) {
            return ClassificationResult.of(EmailClassification.RIDER, 0.92);
        }
        // Patrones de caché
        if (matches(subject, body, "cache", "honorario", "pago", "transferencia")) {
            return ClassificationResult.of(EmailClassification.CACHE, 0.92);
        }
        // Patrones de horario
        if (matches(subject, body, "horario", "llegada", "prueba de sonido", "set time")) {
            return ClassificationResult.of(EmailClassification.HORARIO, 0.90);
        }
        // Patrones de contrato
        if (matches(subject, body, "contrato", "firma", "clausula")) {
            return ClassificationResult.of(EmailClassification.CONTRATO, 0.90);
        }

        // Liquidación o factura mencionada solo en el cuerpo: probable, pero que lo confirme otra capa
        if (containsAny(body, LIQUIDACION)) {
            return ClassificationResult.of(EmailClassification.LIQUIDACION, WEAK);
        }
        if (containsAny(body, FACTURA)) {
            return ClassificationResult.of(EmailClassification.FACTURA, WEAK);
        }

        return ClassificationResult.lowConfidence(); // pasa a capa 2
    }

    private boolean matches(String subject, String body, String... patterns) {
        return containsAny(subject, patterns) || containsAny(body, patterns);
    }

    private static boolean containsAny(String text, String... patterns) {
        for (String pattern : patterns) {
            if (text.contains(pattern)) return true;
        }
        return false;
    }

    private static String normalize(String text) {
        if (text == null) return "";
        return Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }
}
