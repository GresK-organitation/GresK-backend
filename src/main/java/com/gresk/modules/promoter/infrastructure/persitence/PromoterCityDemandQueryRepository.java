package com.gresk.modules.promoter.infrastructure.persitence;

import com.gresk.modules.event.infrastructure.persistence.EventEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Board de demanda "Bring Them" para promotores: artistas con votos activos
 * en una ciudad concreta, con {@code verifiedAttendeeCount} (votantes que ya
 * tienen una reseña con asistencia verificada — ver V58) como señal de
 * calidad frente a la cantidad bruta de votos. No está ligado a un
 * promotor concreto: es dato de mercado, cualquier promotor de esa ciudad lo ve.
 */
public interface PromoterCityDemandQueryRepository extends Repository<EventEntity, UUID> {

    @Query(value = """
            SELECT ds.artist_id                                        AS artistId,
                   a.name                                               AS artistName,
                   a.image_asset_id                                     AS imageAssetId,
                   ds.city_slug                                         AS citySlug,
                   MAX(ds.city)                                         AS cityDisplayName,
                   COUNT(*)                                             AS activeCount,
                   COUNT(DISTINCT verified.user_id)                     AS verifiedAttendeeCount
            FROM   artist_demand_signals ds
            JOIN   artists a ON a.id = ds.artist_id
            LEFT JOIN (
                SELECT DISTINCT r.user_id, ea.artist_id
                FROM reviews r
                JOIN event_artists ea ON ea.event_id = r.event_id
                WHERE r.attendance_verification = 'TICKET_VERIFIED'
            ) verified ON verified.artist_id = ds.artist_id AND verified.user_id = ds.user_id
            WHERE  ds.status = 'ACTIVE' AND ds.city_slug = :citySlug
            GROUP  BY ds.artist_id, a.name, a.image_asset_id, ds.city_slug
            HAVING COUNT(*) >= :minVotes
            ORDER  BY activeCount DESC
            LIMIT  :limit
            """, nativeQuery = true)
    List<CityDemandLeadRow> findLeadsByCity(@Param("citySlug") String citySlug, @Param("minVotes") int minVotes,
                                             @Param("limit") int limit);

    @Query(value = """
            SELECT COUNT(*) FROM (
                SELECT ds.artist_id
                FROM   artist_demand_signals ds
                WHERE  ds.status = 'ACTIVE' AND ds.city_slug = :citySlug
                GROUP  BY ds.artist_id
                HAVING COUNT(*) >= :minVotes
            ) leads
            """, nativeQuery = true)
    long countLeadsInCity(@Param("citySlug") String citySlug, @Param("minVotes") int minVotes);

    @Query(value = """
            SELECT COUNT(*)
            FROM   artist_demand_signals ds
            WHERE  ds.status = 'ACTIVE' AND ds.city_slug = :citySlug AND ds.first_raised_at >= :since
            """, nativeQuery = true)
    long countNewVotesInCitySince(@Param("citySlug") String citySlug, @Param("since") Instant since);
}
