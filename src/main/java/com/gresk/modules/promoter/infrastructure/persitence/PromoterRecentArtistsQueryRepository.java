package com.gresk.modules.promoter.infrastructure.persitence;

import com.gresk.modules.event.infrastructure.persistence.EventEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

/**
 * Artistas que esta promotora ya vinculó a producciones anteriores, ordenados por recencia --
 * alimenta el selector de artistas del formulario de creación con "usados recientemente" antes
 * de forzar una búsqueda completa.
 */
public interface PromoterRecentArtistsQueryRepository extends Repository<EventEntity, UUID> {

    @Query(value = """
            SELECT ea.artist_id      AS artistId,
                   a.name            AS name,
                   a.image_asset_id  AS imageAssetId
            FROM   event_artists ea
            JOIN   events e  ON e.id = ea.event_id
            JOIN   artists a ON a.id = ea.artist_id
            WHERE  e.promoter_id = :promoterId
            GROUP  BY ea.artist_id, a.name, a.image_asset_id
            ORDER  BY MAX(e.created_at) DESC
            LIMIT  :limit
            """, nativeQuery = true)
    List<RecentArtistRow> findRecentArtists(@Param("promoterId") UUID promoterId, @Param("limit") int limit);
}
