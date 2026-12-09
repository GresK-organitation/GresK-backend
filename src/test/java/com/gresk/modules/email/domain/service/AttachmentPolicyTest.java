package com.gresk.modules.email.domain.service;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AttachmentPolicyTest {

    private final AttachmentPolicy policy = new AttachmentPolicy();

    @Test
    void aceptaDocumentosYRechazaEjecutablesYComprimidos() {
        assertTrue(policy.isAllowed("rider.PDF", 1_000));
        assertTrue(policy.isAllowed("liquidacion.xlsx", 1_000));
        assertFalse(policy.isAllowed("instalador.exe", 1_000));
        assertFalse(policy.isAllowed("script.sh", 1_000));
        assertFalse(policy.isAllowed("todo.zip", 1_000));
        assertFalse(policy.isAllowed("sinextension", 1_000));
    }

    @Test
    void rechazaVaciosYDemasiadoGrandes() {
        assertFalse(policy.isAllowed("a.pdf", 0));
        assertFalse(policy.isAllowed("a.pdf", AttachmentPolicy.MAX_BYTES + 1));
        assertTrue(policy.isAllowed("a.pdf", AttachmentPolicy.MAX_BYTES));
    }

    @Test
    void elNombreSeSaneaSinRutasNiControles() {
        assertEquals("rider.pdf", policy.sanitizeFilename("../../etc/rider.pdf"));
        assertEquals("rider.pdf", policy.sanitizeFilename("C:\\docs\\rider.pdf"));
        assertEquals("adjunto", policy.sanitizeFilename("  "));
    }

    @Test
    void laClaveDelObjetoNoDependeDelNombreDelRemitente() {
        UUID p = UUID.randomUUID(), e = UUID.randomUUID(), a = UUID.randomUUID();
        assertEquals("emails/" + p + "/" + e + "/" + a + ".pdf", policy.storageKey(p, e, a, "../../x/Contrato final.PDF"));
    }
}
