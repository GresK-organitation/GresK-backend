package com.gresk.shared.domain.port.out;

import com.gresk.shared.domain.valueobject.AssetId;
import com.gresk.shared.domain.FileUpload;

public interface ImageStoragePort {
    AssetId upload(FileUpload file, String folder);
    AssetId uploadBytes(byte[] content, String filename, String folder);
    void delete(AssetId assetId);
}
