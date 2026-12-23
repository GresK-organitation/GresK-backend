package com.gresk.modules.artist.application.port.in.epk;

import com.gresk.modules.artist.domain.model.epk.EpkAsset;

import java.util.List;
import java.util.UUID;

/** Los materiales del EPK de un artista propio, archivados incluidos. */
public interface ListEpkAssetsUseCase {

    List<EpkAsset> execute(UUID artistId, UUID promoterId);
}
