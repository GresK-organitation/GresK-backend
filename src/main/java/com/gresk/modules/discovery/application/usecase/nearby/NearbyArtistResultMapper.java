package com.gresk.modules.discovery.application.usecase.nearby;

import com.gresk.modules.discovery.domain.model.nearby.LinkedTrack;
import com.gresk.modules.discovery.domain.model.nearby.NearbyArtistResult;
import com.gresk.modules.discovery.domain.model.nearby.NearbyEventGeoRow;
import com.gresk.modules.discovery.domain.model.profile.SizeTier;
import com.gresk.shared.domain.id.ArtistId;
import org.springframework.stereotype.Component;

/** Traduce una fila cruda del radar más su canción vinculada al modelo de dominio {@link NearbyArtistResult}. */
@Component
public class NearbyArtistResultMapper {

    public NearbyArtistResult toResult(NearbyEventGeoRow row, LinkedTrack linkedTrack) {
        return NearbyArtistResult.of(
                ArtistId.of(row.artistId()), row.artistName(), row.imageAssetId(),
                SizeTier.fromDbValue(row.sizeTier()), row.eventId(), row.eventTitle(), row.venueName(),
                row.eventDate(), row.price(), row.distanceMeters(), linkedTrack);
    }
}
