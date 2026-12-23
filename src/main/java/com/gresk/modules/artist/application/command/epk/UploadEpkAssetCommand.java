package com.gresk.modules.artist.application.command.epk;

import com.gresk.shared.domain.FileUpload;

public record UploadEpkAssetCommand(
        String artistId,
        String promoterId,
        String type,
        String label,
        FileUpload file,
        String uploadedByUserId
) {}
