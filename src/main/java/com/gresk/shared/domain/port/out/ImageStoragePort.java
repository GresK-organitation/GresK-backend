package com.gresk.shared.domain.port.out;

import com.gresk.shared.domain.valueobject.AssetId;
import com.gresk.shared.domain.FileUpload;

import java.util.function.Function;

public interface ImageStoragePort {
    AssetId upload(FileUpload file, String folder);
    AssetId uploadBytes(byte[] content, String filename, String folder);
    void delete(AssetId assetId);

    /**
     * Sube una imagen y ejecuta {@code action}, que guarda su id. Si falla, borra la imagen para que no quede huérfana y
     * relanza el error. No hay que llamarlo dentro de una transacción: es {@code action} quien tiene que abrirla y
     * terminarla, o un fallo al confirmarla no borraría la imagen.
     */
    default <T> T uploadThen(FileUpload file, String folder, Function<AssetId, T> action) {
        AssetId uploaded = upload(file, folder);
        try {
            return action.apply(uploaded);
        } catch (RuntimeException failure) {
            try {
                delete(uploaded);
            } catch (RuntimeException deleteFailure) {
                failure.addSuppressed(deleteFailure);   // manda el error que ha impedido guardar
            }
            throw failure;
        }
    }
}
