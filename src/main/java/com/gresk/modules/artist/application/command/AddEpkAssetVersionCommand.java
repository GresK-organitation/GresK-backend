package com.gresk.modules.artist.application.command;

import com.gresk.shared.domain.FileUpload;

public record AddEpkAssetVersionCommand(
        String epkAssetId,
        String promoterId,
        FileUpload file,
        String uploadedByUserId
) {}
