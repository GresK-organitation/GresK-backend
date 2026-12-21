package com.gresk.shared.domain.port.out;

import com.gresk.shared.domain.valueobject.AssetId;
import com.gresk.shared.domain.FileUpload;

public interface RawFileStoragePort {
    AssetId upload(FileUpload file, String folder);
    void    delete(AssetId assetId);
    String  resolveUrl(AssetId assetId);
}
