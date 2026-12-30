package com.gresk.modules.artist.application.command.epk;

import com.gresk.modules.artist.domain.model.epk.EpkAssetType;
import com.gresk.shared.domain.FileUpload;

import java.util.UUID;

public record UploadEpkAssetCommand(UUID artistId, UUID promoterId, EpkAssetType type, String label, FileUpload file) {}
