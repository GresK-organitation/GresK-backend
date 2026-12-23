package com.gresk.modules.artist.application.usecase.epk;

import com.gresk.modules.artist.application.port.in.epk.ListEpkAssetsUseCase;
import com.gresk.modules.artist.domain.model.epk.EpkAsset;
import com.gresk.modules.artist.domain.port.out.epk.EpkAssetRepository;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListEpkAssetsService implements ListEpkAssetsUseCase {

    private final EpkAssetRepository epkAssetRepository;

    @Override
    public List<EpkAsset> execute(String artistId, String promoterId) {
        return epkAssetRepository.findAllByArtistId(ArtistId.of(artistId));
    }
}
