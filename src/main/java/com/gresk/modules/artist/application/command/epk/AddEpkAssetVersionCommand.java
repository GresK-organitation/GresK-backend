package com.gresk.modules.artist.application.command.epk;

import com.gresk.shared.domain.FileUpload;

import java.util.UUID;

public record AddEpkAssetVersionCommand(UUID artistId, UUID epkAssetId, UUID promoterId, FileUpload file) {}
