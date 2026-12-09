package com.gresk.modules.email.application.service;

import com.gresk.modules.email.domain.port.out.MalwareScannerPort;
import com.gresk.modules.email.domain.service.AttachmentPolicy;
import com.gresk.modules.email.domain.service.ContentSniffer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Revisión de seguridad de un fichero antes de guardarlo o enviarlo, en este orden:
 * formato y tamaño permitidos → el contenido corresponde a la extensión → antivirus.
 * Un adjunto que no pasa se bloquea con un motivo legible; si el antivirus no responde se propaga
 * {@link com.gresk.modules.email.domain.exception.ScannerUnavailableException} (no se da por bueno).
 */
@Service
@RequiredArgsConstructor
public class AttachmentScreeningService {

    private final AttachmentPolicy   policy;
    private final ContentSniffer     sniffer;
    private final MalwareScannerPort scanner;

    public Verdict screen(String filename, byte[] content) {
        if (content == null || content.length == 0) {
            return Verdict.blocked("El archivo está vacío.");
        }
        if (content.length > AttachmentPolicy.MAX_BYTES) {
            return Verdict.blocked("Supera el tamaño máximo de 25 MB.");
        }
        if (!policy.isAllowed(filename, content.length)) {
            return Verdict.blocked("Tipo de archivo no permitido.");
        }
        if (!sniffer.matches(filename, content)) {
            return Verdict.blocked("El contenido no corresponde a la extensión del archivo.");
        }
        MalwareScannerPort.ScanResult result = scanner.scan(content);
        if (!result.clean()) {
            return Verdict.blocked("El antivirus detectó una amenaza (" + result.signature() + ").");
        }
        return Verdict.ok();
    }

    public record Verdict(boolean allowed, String reason) {
        static Verdict ok() { return new Verdict(true, null); }
        static Verdict blocked(String reason) { return new Verdict(false, reason); }
    }
}
