package com.gresk.modules.contract.infrastructure.persistence.repository;

import com.gresk.modules.contract.domain.model.ContractStatus;
import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.modules.contract.infrastructure.persistence.entity.ContractEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ContractJpaRepository extends JpaRepository<ContractEntity, UUID> {

    Optional<ContractEntity> findByIdAndPromoterId(UUID id, UUID promoterId);

    Optional<ContractEntity> findByShareToken(String shareToken);

    List<ContractEntity> findByLinkedEventIdIn(Collection<UUID> eventIds);

    @Query("""
            SELECT c FROM ContractEntity c
            WHERE c.promoterId = :promoterId AND (:status IS NULL OR c.status = :status) AND (:type IS NULL OR c.type = :type)
            """)
    Page<ContractEntity> findPage(UUID promoterId, ContractStatus status, ContractType type, Pageable page);

    /** El último contrato con cada artista y nombre de contraparte. */
    @Query(nativeQuery = true, value = """
            SELECT * FROM (
                SELECT DISTINCT ON (c.linked_artist_id, lower(trim(c.party_b_name))) c.* FROM contracts c
                WHERE c.promoter_id = :promoterId AND trim(c.party_b_name) <> ''
                ORDER BY c.linked_artist_id, lower(trim(c.party_b_name)), c.updated_at DESC, c.id DESC) latest
            ORDER BY updated_at DESC, id DESC
            """, countQuery = """
            SELECT count(*) FROM (
                SELECT DISTINCT c.linked_artist_id, lower(trim(c.party_b_name)) FROM contracts c
                WHERE c.promoter_id = :promoterId AND trim(c.party_b_name) <> '') names
            """)
    Page<ContractEntity> findLatestByCounterparty(UUID promoterId, Pageable page);

    /** @param pattern expresión regular con el número entre paréntesis */
    @Query(nativeQuery = true, value = """
            SELECT COALESCE(MAX(CAST(substring(reference_number FROM :pattern) AS integer)), 0) FROM contracts WHERE promoter_id = :promoterId
            """)
    int findLastNumber(UUID promoterId, String pattern);
}
