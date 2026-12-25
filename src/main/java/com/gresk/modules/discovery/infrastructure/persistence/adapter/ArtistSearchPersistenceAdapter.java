package com.gresk.modules.discovery.infrastructure.persistence.adapter;

import com.gresk.modules.discovery.domain.model.profile.NextConcert;
import com.gresk.modules.discovery.domain.model.profile.SizeTier;
import com.gresk.modules.discovery.domain.model.search.DiscoveryArtistSummary;
import com.gresk.modules.discovery.domain.model.search.DiscoveryFilters;
import com.gresk.modules.discovery.domain.model.search.DiscoverySortOption;
import com.gresk.modules.discovery.domain.port.out.ArtistSearchPort;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.valueobject.CitySlug;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Cruza en una consulta los artistas, cómo se presentan en Explora y su perfil de descubrimiento, para poder filtrar, ordenar y paginar en
 * la base de datos. Un artista sin perfil calculado sale como {@code NO_SPOTIFY} y con 0 de GresK Score.
 */
@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ArtistSearchPersistenceAdapter implements ArtistSearchPort {

    private static final String COLUMNS = """
            SELECT a.id, a.name, a.origin, a.image_asset_id, a.avg_rating, a.spotify_image_url,
                   (SELECT string_agg(ag.genre, ',') FROM artist_genres ag WHERE ag.artist_id = a.id) AS genres,
                   COALESCE(dp.size_tier, 'NO_SPOTIFY') AS size_tier, dp.spotify_popularity,
                   COALESCE(dp.gresk_score, 0) AS gresk_score, COALESCE(dp.gresk_review_count, 0) AS reviews,
                   COALESCE(dp.gresk_demand_count, 0) AS demand, COALESCE(dp.has_upcoming_events, false) AS has_upcoming_events,
                   dp.next_event_date, dp.next_event_city,
                   COALESCE(ep.city, TRIM(SPLIT_PART(a.origin, ',', 1))) AS city, ep.style_tags, ep.sounds_like,
                   COALESCE(NULLIF(a.spotify_url, ''), 'https://open.spotify.com/artist/' || a.spotify_artist_id) AS spotify_url
            """;

    private static final String FROM = """
            FROM artists a
            LEFT JOIN artist_discovery_profile dp ON dp.artist_id = a.id
            LEFT JOIN artist_explore_profile ep ON ep.artist_id = a.id
            """;

    private final JdbcClient jdbc;

    @Override
    public PageResult<DiscoveryArtistSummary> search(DiscoveryFilters filters) {
        Map<String, Object> params = new HashMap<>();
        String where = "WHERE " + String.join("\nAND ", conditions(filters, params)) + "\n";
        long total = jdbc.sql("SELECT COUNT(*) " + FROM + where).params(params).query(Long.class).single();
        List<DiscoveryArtistSummary> artists = jdbc.sql(COLUMNS + FROM + where + orderBy(filters.sort()) + " LIMIT :limit OFFSET :offset")
                .params(params).param("limit", filters.page().size()).param("offset", filters.page().offset())
                .query((row, n) -> toSummary(row)).list();
        return new PageResult<>(artists, filters.page(), total);
    }

    /** Solo las condiciones de los filtros que se han pedido. Lo que escribe el cliente va siempre como parámetro. */
    private static List<String> conditions(DiscoveryFilters filters, Map<String, Object> params) {
        List<String> conditions = new ArrayList<>(List.of("COALESCE(ep.visible, true)"));
        if (filters.name() != null) {
            params.put("name", contains(filters.name()));
            conditions.add("(LOWER(a.name) LIKE LOWER(:name) OR LOWER(COALESCE(ep.style_tags, '')) LIKE LOWER(:name))");
        }
        if (!filters.sizeTiers().isEmpty()) {
            params.put("sizeTiers", names(filters.sizeTiers()));
            conditions.add("COALESCE(dp.size_tier, 'NO_SPOTIFY') IN (:sizeTiers)");
        }
        if (filters.city() != null) {
            params.put("city", contains(filters.city()));
            conditions.add("""
                    (TRANSLATE(LOWER(COALESCE(ep.city, a.origin)), 'áéíóúàèìòùü', 'aeiouaeiouu')
                         LIKE TRANSLATE(LOWER(:city), 'áéíóúàèìòùü', 'aeiouaeiouu')
                     OR LOWER(COALESCE(dp.mb_city, '')) LIKE LOWER(:city))""");
        }
        if (filters.country() != null) {
            params.put("country", contains(filters.country()));
            conditions.add("LOWER(COALESCE(dp.mb_country, '')) LIKE LOWER(:country)");
        }
        if (!filters.genres().isEmpty()) {
            params.put("genres", names(filters.genres()));
            conditions.add("EXISTS (SELECT 1 FROM artist_genres ag WHERE ag.artist_id = a.id AND ag.genre IN (:genres))");
        }
        if (!filters.excludeGenres().isEmpty()) {
            params.put("excludeGenres", names(filters.excludeGenres()));
            conditions.add("NOT EXISTS (SELECT 1 FROM artist_genres ag WHERE ag.artist_id = a.id AND ag.genre IN (:excludeGenres))");
        }
        if (filters.liveFilter() != null) conditions.add(live(filters, params));
        if (filters.onlyWithReviews()) conditions.add("dp.gresk_review_count > 0");
        if (filters.onlyWithDemandInMyCity()) conditions.add(demandInMyCity(filters, params));
        if (filters.onlyNewOnPlatform()) conditions.add("a.created_at >= NOW() - INTERVAL '30 days'");
        if (filters.onlyWithMusicBrainz()) conditions.add("dp.musicbrainz_id IS NOT NULL");
        return conditions;
    }

    private static String live(DiscoveryFilters filters, Map<String, Object> params) {
        return switch (filters.liveFilter()) {
            case THIS_WEEK -> "dp.has_upcoming_events AND dp.next_event_date BETWEEN CURRENT_DATE AND CURRENT_DATE + INTERVAL '7 days'";
            case THIS_MONTH -> "dp.has_upcoming_events AND dp.next_event_date BETWEEN CURRENT_DATE AND CURRENT_DATE + INTERVAL '30 days'";
            case IN_MY_CITY -> {
                if (filters.myCity() == null) yield "FALSE";
                params.put("myCity", filters.myCity());
                yield "dp.has_upcoming_events AND LOWER(dp.next_event_city) = LOWER(:myCity)";
            }
            case EVER -> "EXISTS (SELECT 1 FROM event_artists ea WHERE ea.artist_id = a.id)";
        };
    }

    private static String demandInMyCity(DiscoveryFilters filters, Map<String, Object> params) {
        Optional<CitySlug> city = CitySlug.tryFromRaw(filters.myCity());
        if (city.isEmpty()) return "FALSE";
        params.put("myCitySlug", city.get().value());
        return "EXISTS (SELECT 1 FROM artist_demand_signals ds"
                + " WHERE ds.artist_id = a.id AND ds.city_slug = :myCitySlug AND ds.status = 'ACTIVE')";
    }

    private static String orderBy(DiscoverySortOption sort) {
        return "ORDER BY " + switch (sort) {
            case GRESK_SCORE -> "COALESCE(dp.gresk_score, 0) DESC";
            case SMALLEST -> "dp.spotify_popularity ASC NULLS FIRST";
            case MOST_RECENT -> "a.created_at DESC";
            case EARLIEST_DISCOVERY -> "a.created_at ASC";
            case FEED -> """
                    COALESCE(dp.has_upcoming_events AND dp.next_event_date >= CURRENT_DATE, false) DESC,
                    (a.created_at >= NOW() - INTERVAL '30 days') DESC,
                    MD5(a.id::text || CURRENT_DATE::text)""";
        } + ", a.id";
    }

    private static String contains(String text) {
        return "%" + text + "%";
    }

    private static List<String> names(Set<? extends Enum<?>> values) {
        return values.stream().map(Enum::name).toList();
    }

    private static DiscoveryArtistSummary toSummary(ResultSet row) throws SQLException {
        NextConcert next = row.getBoolean("has_upcoming_events")
                ? new NextConcert(row.getObject("next_event_date", LocalDate.class), row.getString("next_event_city")) : null;
        return new DiscoveryArtistSummary(ArtistId.of(row.getObject("id", UUID.class)), row.getString("name"), row.getString("origin"),
                split(row.getString("genres")), row.getString("image_asset_id"), SizeTier.valueOf(row.getString("size_tier")),
                row.getObject("spotify_popularity", Integer.class), row.getBigDecimal("gresk_score"), row.getDouble("avg_rating"),
                row.getInt("reviews"), row.getInt("demand"), next, row.getString("city"), split(row.getString("style_tags")),
                split(row.getString("sounds_like")), row.getString("spotify_url"), row.getString("spotify_image_url"));
    }

    private static List<String> split(String csv) {
        return csv == null || csv.isBlank() ? List.of() : List.of(csv.split(","));
    }
}
