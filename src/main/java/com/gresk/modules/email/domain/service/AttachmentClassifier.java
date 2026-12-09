package com.gresk.modules.email.domain.service;

import com.gresk.modules.email.domain.model.AttachmentKind;
import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Propone el tipo documental de un adjunto por reglas deterministas (coste cero): primero el
 * nombre del fichero y, si no basta, el asunto del email. La promotora lo corrige al validar.
 */
@Component
public class AttachmentClassifier {

    public AttachmentKind classify(String filename, String emailSubject) {
        AttachmentKind byName = match(filename);
        return byName != AttachmentKind.OTRO ? byName : match(emailSubject);
    }

    private static AttachmentKind match(String text) {
        String t = normalize(text);
        if (t.isEmpty()) return AttachmentKind.OTRO;
        if (containsAny(t, "contrato", "contract", "addendum", "adenda")) return AttachmentKind.CONTRATO;
        if (containsAny(t, "rider", "stage plot", "stageplot", "input list", "backline", "hospitality")) return AttachmentKind.RIDER;
        if (containsAny(t, "liquidacion", "settlement")) return AttachmentKind.LIQUIDACION;
        if (containsAny(t, "factura", "invoice")) return AttachmentKind.FACTURA;
        return AttachmentKind.OTRO;
    }

    private static boolean containsAny(String text, String... needles) {
        for (String n : needles) if (text.contains(n)) return true;
        return false;
    }

    private static String normalize(String text) {
        if (text == null) return "";
        return Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replace('_', ' ').replace('-', ' ');
    }
}
