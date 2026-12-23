package com.gresk.modules.artist.application.port.in.epk;

public interface ArchiveEpkAssetUseCase {
    void execute(String epkAssetId, String promoterId);
}
