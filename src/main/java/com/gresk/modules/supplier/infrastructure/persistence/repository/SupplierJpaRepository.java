package com.gresk.modules.supplier.infrastructure.persistence.repository;

import com.gresk.modules.supplier.api.SupplierCategory;
import com.gresk.modules.supplier.infrastructure.persistence.entity.CatalogItemEntity;
import com.gresk.modules.supplier.infrastructure.persistence.entity.SupplierEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SupplierJpaRepository extends JpaRepository<SupplierEntity, UUID> {

    Optional<SupplierEntity> findByIdAndPromoterId(UUID id, UUID promoterId);

    @Query("""
            SELECT s FROM SupplierEntity s
            WHERE s.promoterId = :promoterId
              AND (:category IS NULL OR :category MEMBER OF s.specialties)
              AND (:city IS NULL OR LOWER(s.serviceCity) = LOWER(CAST(:city AS string)))
              AND (:activeOnly = false OR s.active = true)
            """)
    Page<SupplierEntity> search(UUID promoterId, SupplierCategory category, String city, boolean activeOnly, Pageable page);

    @Query("""
            SELECT i FROM CatalogItemEntity i JOIN i.supplier s
            WHERE s.promoterId = :promoterId AND s.active = true AND i.active = true
              AND i.unitPriceCurrency = :currency AND i.category MEMBER OF s.specialties
            ORDER BY i.unitPriceAmount, s.name, s.id, i.position
            """)
    List<CatalogItemEntity> findOffersByPrice(UUID promoterId, String currency);
}
