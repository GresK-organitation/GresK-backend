package com.gresk.modules.promoter.application.port.in;

import com.gresk.modules.promoter.application.dto.RecentArtistDTO;

import java.util.List;
import java.util.UUID;

public interface GetRecentArtistsPort {
    List<RecentArtistDTO> execute(UUID accountId);
}
