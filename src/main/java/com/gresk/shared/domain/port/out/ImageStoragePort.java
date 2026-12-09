package com.gresk.shared.domain.port.out;

import com.gresk.shared.domain.valueobject.AssetId;
import org.springframework.web.multipart.MultipartFile;

public interface ImageStoragePort {
    AssetId upload(MultipartFile file, String folder);
    AssetId uploadBytes(byte[] content, String filename, String folder);
    void delete(AssetId assetId);
}
