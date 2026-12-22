package com.gresk.support;

import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.port.out.ImageStoragePort;
import com.gresk.shared.domain.valueobject.AssetId;

import java.util.LinkedHashSet;
import java.util.Set;

/** Imágenes en memoria: {@link #stored()} son las que quedarían en Cloudinary. */
public class FakeImageStorage implements ImageStoragePort {

    private final Set<String> stored = new LinkedHashSet<>();
    private int uploads;
    private RuntimeException deleteFailure;

    @Override
    public AssetId upload(FileUpload file, String folder) {
        return store(folder);
    }

    @Override
    public AssetId uploadBytes(byte[] content, String filename, String folder) {
        return store(folder);
    }

    @Override
    public void delete(AssetId assetId) {
        if (deleteFailure != null) throw deleteFailure;
        stored.remove(assetId.value());
    }

    public Set<String> stored() {
        return stored;
    }

    public int uploads() {
        return uploads;
    }

    public void failOnDelete(RuntimeException failure) {
        deleteFailure = failure;
    }

    private AssetId store(String folder) {
        String id = folder + "/" + ++uploads;
        stored.add(id);
        return AssetId.of(id);
    }
}
