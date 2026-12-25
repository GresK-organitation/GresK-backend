package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.rider.application.port.in.ListRidersUseCase;
import com.gresk.modules.rider.domain.model.Rider;
import com.gresk.modules.rider.domain.port.out.RiderRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListRidersService implements ListRidersUseCase {

    private final RiderRepository riders;
    private final ArtistApi artists;

    @Override
    public PageResult<Rider> execute(UUID promoterId, UUID artistId, PageQuery page) {
        if (artistId != null) artists.requireOwned(artistId, promoterId);
        return riders.findPage(PromoterId.of(promoterId), artistId == null ? null : ArtistId.of(artistId), page);
    }
}
