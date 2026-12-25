package com.gresk.modules.promoter.infrastructure.persistence.adapter;

import com.gresk.modules.promoter.domain.model.RecentArtist;
import com.gresk.modules.promoter.domain.port.out.RecentArtistsPort;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.port.out.ImageUrlResolverPort;
import com.gresk.shared.domain.valueobject.AssetId;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/** Modelo de lectura sobre los carteles de {@code event} y los nombres de {@code artist}. */
@Repository
@RequiredArgsConstructor
public class RecentArtistsQueryAdapter implements RecentArtistsPort {

    private static final String SQL = """
            SELECT a.id, a.name, a.image_asset_id
            FROM event_artists ea
            JOIN events e ON e.id = ea.event_id
            JOIN artists a ON a.id = ea.artist_id
            WHERE e.promoter_id = :promoterId
            GROUP BY a.id
            ORDER BY MAX(e.created_at) DESC, a.id
            LIMIT :limit""";

    private final JdbcClient jdbc;
    private final ImageUrlResolverPort images;

    @Override
    public List<RecentArtist> findRecent(PromoterId promoterId, int limit) {
        return jdbc.sql(SQL).param("promoterId", promoterId.value()).param("limit", limit)
                .query((row, number) -> new RecentArtist(row.getObject("id", UUID.class), row.getString("name"),
                        images.resolveOrDefault(AssetId.of(row.getString("image_asset_id")))))
                .list();
    }
}
