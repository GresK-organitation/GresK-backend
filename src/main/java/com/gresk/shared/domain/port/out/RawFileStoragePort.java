package com.gresk.shared.domain.port.out;

import com.gresk.shared.domain.valueobject.AssetId;

/** Almacén de documentos que se sirven tal cual (PDF, vectores…), a diferencia de las imágenes de {@link ImageStoragePort}. */
public interface RawFileStoragePort extends UploadStoragePort {

    /** {@code null} si no hay fichero. */
    String resolveUrl(AssetId assetId);
}
