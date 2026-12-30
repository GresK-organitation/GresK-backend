package com.gresk.modules.email.application.port.in;

import com.gresk.shared.domain.port.out.FileStoragePort;

import java.util.UUID;

/** Enlace para bajar un fichero directamente del almacenamiento. Caduca a los cinco minutos. */
public interface GetAttachmentDownloadUrlUseCase {

    FileStoragePort.SignedUrl execute(UUID attachmentId, UUID promoterId);
}
