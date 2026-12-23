package com.gresk.shared.domain.port.out;

import com.gresk.shared.domain.valueobject.AssetId;

/** Almacén de imágenes. */
public interface ImageStoragePort extends UploadStoragePort {

    AssetId uploadBytes(byte[] content, String filename, String folder);
}
