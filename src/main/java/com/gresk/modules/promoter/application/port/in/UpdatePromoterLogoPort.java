package com.gresk.modules.promoter.application.port.in;

import com.gresk.shared.domain.FileUpload;

import java.util.UUID;

public interface UpdatePromoterLogoPort {
    void execute(UUID accountId, FileUpload file);
}
