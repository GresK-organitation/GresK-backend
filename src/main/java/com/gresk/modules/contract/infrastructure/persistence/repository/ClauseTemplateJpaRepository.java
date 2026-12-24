package com.gresk.modules.contract.infrastructure.persistence.repository;

import com.gresk.modules.contract.infrastructure.persistence.entity.ClauseTemplateEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ClauseTemplateJpaRepository extends JpaRepository<ClauseTemplateEntity, UUID> {

    @Query("SELECT c FROM ClauseTemplateEntity c WHERE c.id = :id AND (c.promoterId IS NULL OR c.promoterId = :promoterId)")
    Optional<ClauseTemplateEntity> findVisible(UUID id, UUID promoterId);

    @Query(nativeQuery = true, value = """
            SELECT * FROM clause_templates WHERE system_default AND active AND jsonb_exists(applicable_types, :type) ORDER BY code
            """)
    List<ClauseTemplateEntity> findSystemByType(String type);

    @Query("SELECT c FROM ClauseTemplateEntity c WHERE c.promoterId = :promoterId AND c.active ORDER BY c.title, c.id")
    Page<ClauseTemplateEntity> findOwn(UUID promoterId, Pageable page);

    /** Las de sistema por código, que es el orden en que van en el contrato, y después las propias por título. */
    @Query(nativeQuery = true, value = """
            SELECT * FROM clause_templates
            WHERE active AND (system_default OR promoter_id = :promoterId) AND jsonb_exists(applicable_types, :type)
            ORDER BY system_default DESC, CASE WHEN system_default THEN code ELSE title END, id
            """, countQuery = """
            SELECT count(*) FROM clause_templates
            WHERE active AND (system_default OR promoter_id = :promoterId) AND jsonb_exists(applicable_types, :type)
            """)
    Page<ClauseTemplateEntity> findOffered(UUID promoterId, String type, Pageable page);
}
