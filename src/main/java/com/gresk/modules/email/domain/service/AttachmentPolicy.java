package com.gresk.modules.email.domain.service;

import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Qué adjuntos se aceptan y con qué nombre se guardan. Lista cerrada de formatos documentales:
 * ejecutables, scripts y comprimidos se descartan (no se guardan ni se pueden descargar).
 */
public class AttachmentPolicy {

    public static final long MAX_BYTES = 25L * 1024 * 1024;

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "pdf", "doc", "docx", "odt", "rtf", "txt", "csv",
            "xls", "xlsx", "ods", "ppt", "pptx",
            "png", "jpg", "jpeg", "webp");

    private static final String UNKNOWN_TYPE = "application/octet-stream";

    /** Solo mira la extensión: que el contenido sea de verdad ese formato se comprueba aparte. */
    public boolean isAllowed(String filename) {
        return ALLOWED_EXTENSIONS.contains(extension(filename));
    }

    /** El tipo que declara el remitente, o uno genérico si no dice nada. */
    public String mimeType(String declared) {
        return declared == null || declared.isBlank() || declared.length() > 150 ? UNKNOWN_TYPE : declared;
    }

    /** Nombre seguro para mostrar y para la cabecera de descarga: sin rutas ni caracteres de control. */
    public String sanitizeFilename(String filename) {
        String name = filename == null ? "" : filename;
        name = name.substring(Math.max(name.lastIndexOf('/'), name.lastIndexOf('\\')) + 1);
        name = name.replaceAll("\\p{Cntrl}", "").strip();
        if (name.isEmpty()) name = "adjunto";
        return name.length() > 200 ? name.substring(name.length() - 200) : name;
    }

    /** Clave del objeto en el almacenamiento: nunca depende del nombre que mande el remitente. */
    public String storageKey(UUID promoterId, UUID emailId, UUID attachmentId, String filename) {
        String safeExt = extension(filename);
        return "emails/" + promoterId + "/" + emailId + "/" + attachmentId + (safeExt.isEmpty() ? "" : "." + safeExt);
    }

    private static String extension(String filename) {
        if (filename == null) return "";
        int dot = filename.lastIndexOf('.');
        return dot < 0 ? "" : filename.substring(dot + 1).toLowerCase(Locale.ROOT).strip();
    }
}
