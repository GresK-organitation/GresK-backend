package com.gresk.modules.email.domain.service;

import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.valueobject.ClassificationResult;
import com.gresk.modules.email.domain.model.valueobject.ClassificationSource;
import com.gresk.modules.email.domain.model.valueobject.EmailClassification;
import com.gresk.modules.email.domain.model.valueobject.EmailContent;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.Locale;

/**
 * La primera capa: palabras que delatan de qué va un correo. No cuesta nada. Si ninguna basta, deciden las siguientes.
 *
 * <p>El texto se compara sin tildes ni mayúsculas. Las liquidaciones y las facturas se reconocen por el asunto o por el nombre de un fichero,
 * aunque el cuerpo esté vacío; si solo aparecen en el cuerpo pueden estar ahí de paso, y la seguridad se queda corta a propósito para que lo
 * confirme otra capa.
 */
public class RuleBasedClassifier {

    private static final double STRONG = 0.92;
    private static final double FAIR = 0.90;
    private static final double WEAK = 0.80;

    private static final String[] LIQUIDACION = {"liquidacion", "settlement", "cierre de taquilla", "cierre de caja", "recaudacion"};
    private static final String[] FACTURA = {"factura", "invoice", "albaran"};
    private static final String[] RIDER = {"rider", "backline", "pa system", "monitor", "soundcheck"};
    private static final String[] CACHE = {"cache", "honorario", "pago", "transferencia"};
    private static final String[] HORARIO = {"horario", "llegada", "prueba de sonido", "set time"};
    private static final String[] CONTRATO = {"contrato", "firma", "clausula"};

    public ClassificationResult classify(EmailMessage email) {
        // La conversación ya está en una producción o un evento: es su continuación
        if (email.isInThread() && email.getLink().isLinked()) return result(EmailClassification.CONTINUATION, 1.0);

        EmailContent content = email.getContent();
        String title = normalize(content.subject()) + " " + normalize(String.join(" ", content.attachmentNames()));
        String body = normalize(content.bodyText());
        String text = normalize(content.subject()) + "\n" + body;

        if (containsAny(title, LIQUIDACION)) return result(EmailClassification.LIQUIDACION, STRONG);
        if (containsAny(title, FACTURA)) return result(EmailClassification.FACTURA, STRONG);
        if (containsAny(text, RIDER)) return result(EmailClassification.RIDER, STRONG);
        if (containsAny(text, CACHE)) return result(EmailClassification.CACHE, STRONG);
        if (containsAny(text, HORARIO)) return result(EmailClassification.HORARIO, FAIR);
        if (containsAny(text, CONTRATO)) return result(EmailClassification.CONTRATO, FAIR);
        if (containsAny(body, LIQUIDACION)) return result(EmailClassification.LIQUIDACION, WEAK);
        if (containsAny(body, FACTURA)) return result(EmailClassification.FACTURA, WEAK);
        return ClassificationResult.unknown(ClassificationSource.RULES);
    }

    private static ClassificationResult result(EmailClassification classification, double confidence) {
        return new ClassificationResult(classification, confidence, ClassificationSource.RULES);
    }

    private static boolean containsAny(String text, String... patterns) {
        return Arrays.stream(patterns).anyMatch(text::contains);
    }

    private static String normalize(String text) {
        return text == null ? "" : Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }
}
