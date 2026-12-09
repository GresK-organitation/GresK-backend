package com.gresk.modules.email.domain.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ContentSnifferTest {

    private final ContentSniffer sniffer = new ContentSniffer();

    private static byte[] bytes(int... v) {
        byte[] b = new byte[v.length + 16];
        for (int i = 0; i < v.length; i++) b[i] = (byte) v[i];
        return b;
    }

    @Test
    void aceptaCadaFormatoCuandoElContenidoCorresponde() {
        assertTrue(sniffer.matches("a.pdf", "%PDF-1.7 ...".getBytes()));
        assertTrue(sniffer.matches("a.png", bytes(0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A)));
        assertTrue(sniffer.matches("a.JPG", bytes(0xFF, 0xD8, 0xFF, 0xE0)));
        assertTrue(sniffer.matches("a.docx", bytes('P', 'K', 3, 4)));
        assertTrue(sniffer.matches("a.xls", bytes(0xD0, 0xCF, 0x11, 0xE0, 0xA1, 0xB1, 0x1A, 0xE1)));
        assertTrue(sniffer.matches("a.rtf", "{\\rtf1\\ansi".getBytes()));
        assertTrue(sniffer.matches("a.csv", "a,b\n1,2\n".getBytes()));
        assertTrue(sniffer.matches("a.webp", "RIFF....WEBPVP8 ".getBytes()));
    }

    @Test
    void rechazaUnPdfQueEnRealidadEsOtraCosa() {
        assertFalse(sniffer.matches("factura.pdf", "<html><script>x</script></html>".getBytes()));
        assertFalse(sniffer.matches("factura.pdf", bytes('M', 'Z', 0x90, 0)));
        assertFalse(sniffer.matches("foto.png", bytes(0xFF, 0xD8, 0xFF)));
    }

    @Test
    void rechazaEjecutablesAunqueLlevenExtensionInocua() {
        assertFalse(sniffer.matches("notas.txt", bytes('M', 'Z', 0x90, 0)));
        assertFalse(sniffer.matches("notas.txt", bytes(0x7F, 'E', 'L', 'F')));
        assertFalse(sniffer.matches("notas.txt", "#!/bin/sh\nrm -rf /".getBytes()));
    }

    @Test
    void unTxtConBytesNulosNoEsTexto() {
        assertFalse(sniffer.matches("a.txt", new byte[]{'h', 0, 'i'}));
        assertFalse(sniffer.matches("a.txt", new byte[0]));
    }

    @Test
    void unaExtensionDesconocidaNuncaCoincide() {
        assertFalse(sniffer.matches("a.exe", "MZ".getBytes()));
        assertFalse(sniffer.matches("sinextension", "hola".getBytes()));
    }
}
