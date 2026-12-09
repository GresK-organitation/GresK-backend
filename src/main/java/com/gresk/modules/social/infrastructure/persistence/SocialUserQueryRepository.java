package com.gresk.modules.social.infrastructure.persistence;

import com.gresk.modules.user.infrastructure.persistence.entity.UserEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Repositorio de solo lectura sobre la tabla `users` (módulo `user`). Vive en
 * `social` para evitar dependencias inversas hacia `user` — mismo criterio
 * documentado en UserEventQueryRepository/DiscoveryArtistQueryRepository. No
 * hay infraestructura full-text/trigram en el proyecto, así que la búsqueda
 * usa `LIKE` sobre nombre/ciudad, igual que DiscoveryArtistQueryRepository.
 */
public interface SocialUserQueryRepository extends Repository<UserEntity, UUID> {

    @Query(value = """
            SELECT * FROM users u
            WHERE LOWER(u.name) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(u.city) LIKE LOWER(CONCAT('%', :query, '%'))
            ORDER BY u.name ASC
            LIMIT :limit OFFSET :offset
            """, nativeQuery = true)
    List<UserEntity> search(@Param("query") String query, @Param("limit") int limit, @Param("offset") long offset);

    @Query("SELECT u FROM UserEntity u WHERE u.id IN :ids")
    List<UserEntity> findByIds(@Param("ids") Collection<UUID> ids);

    @Query("""
            SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END
            FROM UserEntity u
            WHERE u.id = :id
            """)
    boolean existsById(@Param("id") UUID id);
}
