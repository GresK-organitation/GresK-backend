package com.gresk.support;

import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.port.out.VideoStoragePort;
import com.gresk.shared.domain.valueobject.AssetId;
import com.gresk.shared.domain.valueobject.VideoUploadResult;

import java.util.LinkedHashSet;
import java.util.Set;

/** Vídeos en memoria: {@link #stored()} son los que quedarían en Cloudinary. */
public class FakeVideoStorage implements VideoStoragePort {

    private final Set<String> stored = new LinkedHashSet<>();
    private int duration = 10;
    private int uploads;

    @Override
    public VideoUploadResult upload(FileUpload file, String folder) {
        String id = folder + "/" + ++uploads;
        stored.add(id);
        return new VideoUploadResult(AssetId.of(id), duration);
    }

    @Override
    public void delete(AssetId assetId) {
        stored.remove(assetId.value());
    }

    public Set<String> stored() {
        return stored;
    }

    /** Lo que durarán los próximos vídeos que se suban. */
    public void nextVideosLast(int seconds) {
        duration = seconds;
    }
}
