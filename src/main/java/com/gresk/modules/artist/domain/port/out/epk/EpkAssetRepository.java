package com.gresk.modules.artist.domain.port.out.epk;

import com.gresk.modules.artist.domain.model.epk.EpkAsset;
import com.gresk.modules.artist.domain.model.epk.EpkAssetId;
import com.gresk.modules.artist.domain.model.epk.EpkAssetType;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;

import java.util.List;
import java.util.Optional;

public interface EpkAssetRepository {
    EpkAsset save(EpkAsset asset);
    Optional<EpkAsset> findById(EpkAssetId id);
    Optional<EpkAsset> findByIdAndPromoterId(EpkAssetId id, PromoterId promoterId);
    List<EpkAsset> findAllByArtistId(ArtistId artistId);
    List<EpkAsset> findAllByArtistIdAndType(ArtistId artistId, EpkAssetType type);
    void deleteById(EpkAssetId id);
}
