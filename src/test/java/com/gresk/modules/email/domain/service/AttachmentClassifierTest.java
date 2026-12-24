package com.gresk.modules.email.domain.service;

import com.gresk.modules.email.domain.model.valueobject.AttachmentKind;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AttachmentClassifierTest {

    private final AttachmentClassifier classifier = new AttachmentClassifier();

    @Test
    void clasificaPorElNombreDelFichero() {
        assertEquals(AttachmentKind.CONTRATO, classifier.classify("Contrato_firmado_v2.pdf", "Hola"));
        assertEquals(AttachmentKind.RIDER, classifier.classify("Rider-técnico 2026.pdf", null));
        assertEquals(AttachmentKind.FACTURA, classifier.classify("Factura 0042.pdf", ""));
        assertEquals(AttachmentKind.LIQUIDACION, classifier.classify("liquidación bar.xlsx", null));
    }

    @Test
    void siElNombreNoAyudaUsaElAsuntoDelEmail() {
        assertEquals(AttachmentKind.LIQUIDACION,
                classifier.classify("scan0001.pdf", "Liquidación Rock en la Rambla"));
    }

    @Test
    void sinPistasEsOtro() {
        assertEquals(AttachmentKind.OTRO, classifier.classify("foto.jpg", "Hola"));
        assertEquals(AttachmentKind.OTRO, classifier.classify(null, null));
    }
}
