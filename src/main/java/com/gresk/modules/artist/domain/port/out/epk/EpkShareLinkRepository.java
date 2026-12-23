package com.gresk.modules.artist.domain.port.out.epk;

import com.gresk.modules.artist.domain.model.epk.EpkAssetId;
import com.gresk.modules.artist.domain.model.epk.EpkShareLink;
import com.gresk.modules.artist.domain.model.epk.EpkShareLinkId;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface EpkShareLinkRepository {
    EpkShareLink save(EpkShareLink link);
    Optional<EpkShareLink> findById(EpkShareLinkId id);
    Optional<EpkShareLink> findByToken(String token);
    List<EpkShareLink> findAllByEpkAssetId(EpkAssetId epkAssetId);
    void deleteExpiredBefore(Instant cutoff);
}
