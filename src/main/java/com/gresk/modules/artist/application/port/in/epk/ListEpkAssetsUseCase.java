package com.gresk.modules.artist.application.port.in.epk;

import com.gresk.modules.artist.domain.model.epk.EpkAsset;

import java.util.List;

public interface ListEpkAssetsUseCase {
    List<EpkAsset> execute(String artistId, String promoterId);
}
