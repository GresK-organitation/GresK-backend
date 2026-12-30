package com.gresk.modules.email.domain.service;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AttachmentPolicyTest {

    private final AttachmentPolicy policy = new AttachmentPolicy();

    @Test
    void aceptaDocumentosYRechazaEjecutablesYComprimidos() {
        assertTrue(policy.isAllowed("rider.PDF"));
        assertTrue(policy.isAllowed("liquidacion.xlsx"));
        assertFalse(policy.isAllowed("instalador.exe"));
        assertFalse(policy.isAllowed("script.sh"));
        assertFalse(policy.isAllowed("todo.zip"));
        assertFalse(policy.isAllowed("sinextension"));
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
