package com.gresk.modules.promoter.application.port.in;

import com.gresk.shared.domain.FileUpload;

import java.util.UUID;

/** Sube un logo nuevo y lo pone en el perfil. */
public interface UpdatePromoterLogoUseCase {

    void execute(UUID promoterId, FileUpload file);
}
