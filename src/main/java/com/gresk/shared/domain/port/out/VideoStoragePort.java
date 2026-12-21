package com.gresk.shared.domain.port.out;

import com.gresk.shared.domain.valueobject.AssetId;
import com.gresk.shared.domain.valueobject.VideoUploadResult;
import com.gresk.shared.domain.FileUpload;

public interface VideoStoragePort {
    VideoUploadResult upload(FileUpload file, String folder);
    void delete(AssetId assetId);
}
