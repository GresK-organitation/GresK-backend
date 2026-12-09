package com.gresk.modules.discovery.application.usecase.support;

import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.discovery.domain.model.SizeTier;
import com.gresk.modules.discovery.domain.model.proximity.LinkedTrack;
import com.gresk.modules.discovery.domain.model.proximity.NearbyArtistResult;
import com.gresk.modules.discovery.domain.port.out.NearbyEventGeoRow;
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
