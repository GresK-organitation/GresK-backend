package com.gresk.modules.journal.domain.model;

import com.gresk.modules.journal.domain.exception.InvalidJournalEntryException;
import com.gresk.shared.domain.valueobject.AssetId;

import java.util.Objects;

/** Una foto o un vídeo de hasta 15 segundos. Las fotos no llevan duración. */
public record JournalMedia(JournalMediaId id, JournalMediaType mediaType, AssetId assetId, int displayOrder, Integer durationSeconds) {

    private static final int MAX_VIDEO_SECONDS = 15;

    public JournalMedia {
        Objects.requireNonNull(id, "El id es obligatorio");
        Objects.requireNonNull(mediaType, "El tipo es obligatorio");
        Objects.requireNonNull(assetId, "El archivo es obligatorio");
        if (assetId.isEmpty()) throw new InvalidJournalEntryException("Falta el archivo.");
        if (mediaType == JournalMediaType.PHOTO && durationSeconds != null) {
            throw new InvalidJournalEntryException("Una foto no puede tener duración.");
        }
        if (mediaType == JournalMediaType.VIDEO && (durationSeconds == null || durationSeconds <= 0)) {
            throw new InvalidJournalEntryException("No se ha podido leer la duración del vídeo.");
        }
        if (mediaType == JournalMediaType.VIDEO && durationSeconds > MAX_VIDEO_SECONDS) {
            throw new InvalidJournalEntryException("El vídeo no puede durar más de " + MAX_VIDEO_SECONDS + " segundos.");
        }
    }
}
