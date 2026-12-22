package com.gresk.shared.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ContentSnifferTest {

    private static byte[] bytes(int... v) {
        byte[] b = new byte[v.length + 16];
        for (int i = 0; i < v.length; i++) b[i] = (byte) v[i];
        return b;
    }

    @Test
    void aceptaCadaFormatoCuandoElContenidoCorresponde() {
        assertTrue(ContentSniffer.matches("a.pdf", "%PDF-1.7 ...".getBytes()));
        assertTrue(ContentSniffer.matches("a.png", bytes(0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A)));
        assertTrue(ContentSniffer.matches("a.JPG", bytes(0xFF, 0xD8, 0xFF, 0xE0)));
        assertTrue(ContentSniffer.matches("a.docx", bytes('P', 'K', 3, 4)));
        assertTrue(ContentSniffer.matches("a.xls", bytes(0xD0, 0xCF, 0x11, 0xE0, 0xA1, 0xB1, 0x1A, 0xE1)));
        assertTrue(ContentSniffer.matches("a.rtf", "{\\rtf1\\ansi".getBytes()));
        assertTrue(ContentSniffer.matches("a.csv", "a,b\n1,2\n".getBytes()));
        assertTrue(ContentSniffer.matches("a.webp", "RIFF....WEBPVP8 ".getBytes()));
    }

    @Test
    void rechazaUnPdfQueEnRealidadEsOtraCosa() {
        assertFalse(ContentSniffer.matches("factura.pdf", "<html><script>x</script></html>".getBytes()));
        assertFalse(ContentSniffer.matches("factura.pdf", bytes('M', 'Z', 0x90, 0)));
        assertFalse(ContentSniffer.matches("foto.png", bytes(0xFF, 0xD8, 0xFF)));
    }

    @Test
    void rechazaEjecutablesAunqueLlevenExtensionInocua() {
        assertFalse(ContentSniffer.matches("notas.txt", bytes('M', 'Z', 0x90, 0)));
        assertFalse(ContentSniffer.matches("notas.txt", bytes(0x7F, 'E', 'L', 'F')));
        assertFalse(ContentSniffer.matches("notas.txt", "#!/bin/sh\nrm -rf /".getBytes()));
    }

    @Test
    void unTxtConBytesNulosNoEsTexto() {
        assertFalse(ContentSniffer.matches("a.txt", new byte[]{'h', 0, 'i'}));
        assertFalse(ContentSniffer.matches("a.txt", new byte[0]));
    }

    @Test
    void unaExtensionDesconocidaNuncaCoincide() {
        assertFalse(ContentSniffer.matches("a.exe", "MZ".getBytes()));
        assertFalse(ContentSniffer.matches("sinextension", "hola".getBytes()));
    }

    @Test
    void distingueFotosDeVideosPorElContenido() {
        assertTrue(ContentSniffer.isImage(bytes(0xFF, 0xD8, 0xFF, 0xE0)));
        assertTrue(ContentSniffer.isImage("GIF89a........".getBytes()));
        assertTrue(ContentSniffer.isImage("\0\0\0\30ftypheic....".getBytes()));
        assertFalse(ContentSniffer.isImage("\0\0\0\30ftypisom....".getBytes()));
        assertTrue(ContentSniffer.isVideo("\0\0\0\30ftypisom....".getBytes()));
        assertTrue(ContentSniffer.isVideo("\0\0\0\24ftypqt  ....".getBytes()));
        assertTrue(ContentSniffer.isVideo(bytes(0x1A, 0x45, 0xDF, 0xA3)));
        assertFalse(ContentSniffer.isVideo("\0\0\0\30ftypheic....".getBytes()));
    }

    @Test
    void unSvgNoEsUnaFotoPorquePuedeLlevarScripts() {
        byte[] svg = "<svg xmlns='http://www.w3.org/2000/svg'><script>x</script></svg>".getBytes();
        assertFalse(ContentSniffer.isImage(svg));
        assertTrue(ContentSniffer.matches("logo.svg", svg));
    }
}
