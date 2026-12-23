package com.gresk.modules.artist.infrastructure.persistence.adapter.profile;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.artist.api.ArtistView;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.DoubleSupplier;

/** Consultas y contadores para otros módulos: SQL directo, sin cargar el agregado. */
@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ArtistApiAdapter implements ArtistApi {

    private final JdbcClient jdbc;

    @Override
    public List<ArtistView> findAll(Collection<UUID> artistIds) {
        if (artistIds.isEmpty()) return List.of();
        return jdbc.sql("SELECT id, name, image_asset_id FROM artists WHERE id IN (:ids)")
                .param("ids", artistIds)
                .query((row, n) -> new ArtistView(row.getObject("id", UUID.class), row.getString("name"), row.getString("image_asset_id")))
                .list();
    }

    @Override
    public Set<UUID> findIdsByName(String text, int limit) {
        return jdbc.sql("SELECT id FROM artists WHERE LOWER(name) LIKE '%' || LOWER(:text) || '%' ORDER BY name, id LIMIT :limit")
                .param("text", text)
                .param("limit", limit)
                .query(UUID.class).set();
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void countEvent(Collection<UUID> artistIds) {
        // Siempre en el mismo orden: dos carteles con los mismos artistas no se bloquean entre sí.
        artistIds.stream().distinct().sorted().forEach(id ->
                jdbc.sql("UPDATE artists SET events_played = events_played + 1, version = version + 1, updated_at = NOW() WHERE id = :id")
                        .param("id", id).update());
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void updateRating(UUID artistId, DoubleSupplier average) {
        boolean exists = jdbc.sql("SELECT id FROM artists WHERE id = :id FOR UPDATE").param("id", artistId)
                .query(UUID.class).optional().isPresent();
        if (!exists) return;
        jdbc.sql("UPDATE artists SET avg_rating = :average, version = version + 1, updated_at = NOW() WHERE id = :id")
                .param("average", average.getAsDouble()).param("id", artistId).update();
    }
}
