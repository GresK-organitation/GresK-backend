package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.api.AttachmentScreeningApi;
import com.gresk.modules.email.domain.port.out.MalwareScannerPort;
import com.gresk.modules.email.domain.service.AttachmentPolicy;
import com.gresk.shared.domain.ContentSniffer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Decide si un fichero se admite: formato y tamaño, que el contenido sea el de su extensión y, al final, el antivirus. */
@Component
@RequiredArgsConstructor
class AttachmentScreening implements AttachmentScreeningApi {

    private final AttachmentPolicy policy;
    private final MalwareScannerPort scanner;

    @Override
    public Optional<String> findProblem(String filename, byte[] content) {
        if (content == null || content.length == 0) return Optional.of("El archivo está vacío.");
        if (content.length > AttachmentPolicy.MAX_BYTES) return Optional.of("Supera el tamaño máximo de 25 MB.");
        if (!policy.isAllowed(filename)) return Optional.of("Tipo de archivo no permitido.");
        if (!ContentSniffer.matches(filename, content)) return Optional.of("El contenido no corresponde a la extensión del archivo.");
        MalwareScannerPort.ScanResult result = scanner.scan(content);
        return result.clean() ? Optional.empty() : Optional.of("El antivirus detectó una amenaza (" + result.signature() + ").");
    }
}
