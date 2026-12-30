package com.gresk.modules.journal.application.usecase;

import com.gresk.modules.journal.domain.model.JournalEntry;
import com.gresk.modules.journal.domain.model.JournalMedia;
import com.gresk.modules.journal.domain.model.JournalMediaType;
import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.exception.DomainException;
import com.gresk.shared.domain.port.out.ImageStoragePort;
import com.gresk.shared.domain.port.out.VideoStoragePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.function.Consumer;
import java.util.function.Function;

/** Dónde se guardan las fotos y los vídeos del diario. */
@Slf4j
@Component
@RequiredArgsConstructor
class JournalMediaStorage {

    private static final String PHOTOS = "journal/photos";
    private static final String VIDEOS = "journal/videos";

    private final ImageStoragePort images;
    private final VideoStoragePort videos;

    /** Sube el fichero y ejecuta {@code save} con la forma de añadirlo a la entrada. Si falla, no queda subido. */
    JournalEntry uploadThen(JournalMediaType type, FileUpload file, Function<Consumer<JournalEntry>, JournalEntry> save) {
        return switch (type) {
            case PHOTO -> images.uploadThen(file, PHOTOS, photo -> save.apply(entry -> entry.addPhoto(photo)));
            case VIDEO -> videos.uploadThen(file, VIDEOS,
                    video -> save.apply(entry -> entry.addVideo(video.assetId(), video.durationSeconds())));
        };
    }

    /** Borra ficheros que ya no están en ninguna entrada. Si el almacén falla queda un fichero suelto, pero el diario está bien. */
    void delete(Collection<JournalMedia> media) {
        for (JournalMedia item : media) {
            try {
                if (item.mediaType() == JournalMediaType.PHOTO) images.delete(item.assetId());
                else videos.delete(item.assetId());
            } catch (DomainException e) {
                log.warn("No se ha podido borrar {} del almacén", item.assetId().value(), e);
            }
        }
    }
}
