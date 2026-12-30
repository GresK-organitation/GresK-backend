package com.gresk.modules.artist.domain.port.out.epk;

import com.gresk.modules.artist.domain.model.epk.EpkAsset;
import com.gresk.modules.artist.domain.model.epk.EpkAssetId;
import com.gresk.shared.domain.id.ArtistId;

import java.util.List;
import java.util.Optional;

/** Los materiales del EPK de cada artista, con todas sus versiones. */
public interface EpkAssetRepository {

    EpkAsset save(EpkAsset asset);

    Optional<EpkAsset> findById(EpkAssetId id);

    /** Los del artista, archivados incluidos, del más antiguo al más reciente. */
    List<EpkAsset> findByArtistId(ArtistId artistId);
}
