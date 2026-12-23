package com.gresk.shared.domain.port.out;

import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.valueobject.AssetId;
import com.gresk.shared.domain.valueobject.VideoUploadResult;

import java.util.function.Function;

/** Almacén de vídeos cortos. */
public interface VideoStoragePort {

    /** @return el id del vídeo y su duración real, después de recortarlo si hacía falta */
    VideoUploadResult upload(FileUpload file, String folder);

    void delete(AssetId assetId);

    /** Como {@link UploadStoragePort#uploadThen}: si {@code action} falla, borra el vídeo y relanza el error. */
    default <T> T uploadThen(FileUpload file, String folder, Function<VideoUploadResult, T> action) {
        VideoUploadResult uploaded = upload(file, folder);
        try {
            return action.apply(uploaded);
        } catch (RuntimeException failure) {
            try {
                delete(uploaded.assetId());
            } catch (RuntimeException deleteFailure) {
                failure.addSuppressed(deleteFailure);   // manda el error que ha impedido guardar
            }
            throw failure;
        }
    }
}
