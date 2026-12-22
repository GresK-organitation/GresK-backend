package com.gresk.shared.domain;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;

/**
 * Comprueba que el contenido real de un fichero corresponde a su extensión mirando los primeros
 * bytes ("magic numbers"). Evita el disfraz clásico: un ejecutable o un HTML renombrado a .pdf.
 */
public final class ContentSniffer {

    private static final byte[] OLE2 = {(byte) 0xD0, (byte) 0xCF, 0x11, (byte) 0xE0, (byte) 0xA1, (byte) 0xB1, 0x1A, (byte) 0xE1};
    private static final byte[] ZIP  = {'P', 'K', 0x03, 0x04};
    private static final byte[] PNG  = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] WEBM = {0x1A, 0x45, (byte) 0xDF, (byte) 0xA3};

    /** Marcas de los contenedores ISO (mp4, mov, heic, avif): dicen qué hay dentro. */
    private static final Set<String> ISO_IMAGES = Set.of("heic", "heix", "heim", "heis", "mif1", "msf1", "avif", "avis");

    private ContentSniffer() {}

    /** @return true si el contenido es coherente con la extensión del nombre de fichero. */
    public static boolean matches(String filename, byte[] content) {
        if (content == null || content.length == 0) return false;
        if (looksExecutable(content)) return false;

        return switch (extension(filename)) {
            case "pdf"  -> containsWithin(content, "%PDF-", 1024);
            case "png"  -> startsWith(content, PNG);
            case "jpg", "jpeg" -> startsWith(content, JPEG);
            case "gif"  -> isGif(content);
            case "heic", "heif", "avif" -> isIsoImage(content);
            case "svg"  -> isText(content) && containsWithin(content, "<svg", 4096);
            case "ai"   -> containsWithin(content, "%PDF-", 1024) || isPostScript(content);
            case "eps"  -> isPostScript(content);
            case "webp" -> isWebp(content);
            case "docx", "xlsx", "pptx", "odt", "ods", "zip" -> startsWith(content, ZIP);
            case "doc", "xls", "ppt" -> startsWith(content, OLE2);
            case "rtf"  -> startsWith(content, ascii("{\\rtf"));
            case "txt", "csv" -> isText(content);
            default -> false;
        };
    }

    /** Una foto de las que hacen los móviles y las cámaras. SVG no: puede llevar scripts. */
    public static boolean isImage(byte[] content) {
        return startsWith(content, JPEG) || startsWith(content, PNG) || isGif(content) || isWebp(content) || isIsoImage(content);
    }

    /** MP4, MOV o WebM. */
    public static boolean isVideo(byte[] content) {
        return startsWith(content, WEBM) || (isIsoContainer(content) && !isIsoImage(content));
    }

    private static boolean isGif(byte[] c) {
        return startsWith(c, ascii("GIF87a")) || startsWith(c, ascii("GIF89a"));
    }

    private static boolean isWebp(byte[] c) {
        return startsWith(c, ascii("RIFF")) && "WEBP".equals(text(c, 8));
    }

    private static boolean isIsoContainer(byte[] c) {
        return "ftyp".equals(text(c, 4));
    }

    private static boolean isIsoImage(byte[] c) {
        return isIsoContainer(c) && ISO_IMAGES.contains(text(c, 8));
    }

    private static boolean isPostScript(byte[] c) {
        return startsWith(c, ascii("%!PS")) || startsWith(c, new byte[]{(byte) 0xC5, (byte) 0xD0, (byte) 0xD3, (byte) 0xC6});
    }

    private static byte[] ascii(String text) {
        return text.getBytes(StandardCharsets.US_ASCII);
    }

    /** Los cuatro caracteres que empiezan en {@code offset}; vacío si no llega. */
    private static String text(byte[] c, int offset) {
        return c.length < offset + 4 ? "" : new String(c, offset, 4, StandardCharsets.US_ASCII);
    }

    private static boolean looksExecutable(byte[] c) {
        return startsWith(c, new byte[]{'M', 'Z'})                       // Windows PE
                || startsWith(c, new byte[]{0x7F, 'E', 'L', 'F'})        // Linux ELF
                || startsWith(c, new byte[]{(byte) 0xCF, (byte) 0xFA, (byte) 0xED, (byte) 0xFE}) // Mach-O
                || startsWith(c, new byte[]{(byte) 0xCA, (byte) 0xFE, (byte) 0xBA, (byte) 0xBE}) // Mach-O fat / Java class
                || startsWith(c, new byte[]{'#', '!'});                  // script con shebang
    }

    /** Texto plano: sin bytes nulos en los primeros 8 KB. */
    private static boolean isText(byte[] c) {
        int n = Math.min(c.length, 8192);
        for (int i = 0; i < n; i++) if (c[i] == 0) return false;
        return true;
    }

    private static boolean startsWith(byte[] c, byte[] prefix) {
        if (c.length < prefix.length) return false;
        for (int i = 0; i < prefix.length; i++) if (c[i] != prefix[i]) return false;
        return true;
    }

    private static boolean containsWithin(byte[] c, String needle, int window) {
        String head = new String(c, 0, Math.min(c.length, window), StandardCharsets.ISO_8859_1);
        return head.contains(needle);
    }

    private static String extension(String filename) {
        if (filename == null) return "";
        int dot = filename.lastIndexOf('.');
        return dot < 0 ? "" : filename.substring(dot + 1).toLowerCase(Locale.ROOT).strip();
    }
}
