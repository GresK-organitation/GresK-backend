package com.gresk.modules.artist.infrastructure.persistence.repository.documents;

import com.gresk.modules.artist.infrastructure.persistence.entity.documents.DocumentExpiryAlertEntity;
import com.gresk.shared.domain.valueobject.IdentityDocumentType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface DocumentExpiryAlertJpaRepository extends JpaRepository<DocumentExpiryAlertEntity, UUID> {

    Optional<DocumentExpiryAlertEntity> findByIdAndPromoterId(UUID id, UUID promoterId);

    Page<DocumentExpiryAlertEntity> findByPromoterId(UUID promoterId, Pageable page);

    boolean existsByBandMemberIdAndDocumentTypeAndExpiryDate(UUID bandMemberId, IdentityDocumentType documentType,
                                                             LocalDate expiryDate);
}
