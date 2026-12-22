package com.gresk.modules.user.infrastructure.persistence.repository;

import com.gresk.modules.user.infrastructure.persistence.entity.UserEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface UserJpaRepository extends JpaRepository<UserEntity, UUID> {

    /** Con los géneros y los roles en la misma consulta, para no pedirlos usuario a usuario. */
    @EntityGraph(attributePaths = {"musicGenres", "roles"})
    List<UserEntity> findByIdIn(Collection<UUID> ids);

    /** Solo los ids: paginar a la vez que se traen los géneros obligaría a hacerlo en memoria. */
    @Query("""
            SELECT u.id FROM UserEntity u
            WHERE LOWER(u.name) LIKE LOWER(CONCAT('%', :text, '%'))
               OR LOWER(u.city) LIKE LOWER(CONCAT('%', :text, '%'))
            ORDER BY u.name, u.id""")
    List<UUID> searchIds(@Param("text") String text, Pageable page);
}
