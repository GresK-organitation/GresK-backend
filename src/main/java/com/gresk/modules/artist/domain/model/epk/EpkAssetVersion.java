package com.gresk.modules.artist.domain.model.epk;

import com.gresk.shared.domain.valueobject.AssetId;

import java.time.Instant;
import java.util.Objects;

/**
 * Una versión de un material del EPK. No cambia nunca: para corregirla se sube otra. Las versiones se guardan con su
 * {@link EpkAsset}, que es quien las numera.
 *
 * @param uploadedBy id de la cuenta que la subió
 */
public record EpkAssetVersion(int versionNumber, AssetId storedFile, String fileName, String mimeType, long fileSizeBytes,
                              String uploadedBy, Instant uploadedAt) {

    public EpkAssetVersion {
        Objects.requireNonNull(storedFile);
        Objects.requireNonNull(uploadedAt);
        fileName = fileName == null || fileName.isBlank() ? "archivo" : fileName.trim();
        mimeType = mimeType == null || mimeType.isBlank() ? "application/octet-stream" : mimeType;
    }
}
