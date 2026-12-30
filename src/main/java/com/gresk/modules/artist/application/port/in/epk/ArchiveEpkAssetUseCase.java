package com.gresk.modules.artist.application.port.in.epk;

import java.util.UUID;

/** Archiva un material: se sigue viendo, pero no admite versiones nuevas. */
public interface ArchiveEpkAssetUseCase {

    void execute(UUID artistId, UUID epkAssetId, UUID promoterId);
}
