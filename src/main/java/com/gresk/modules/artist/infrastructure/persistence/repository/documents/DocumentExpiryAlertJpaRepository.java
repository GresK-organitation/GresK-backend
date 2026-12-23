package com.gresk.modules.artist.infrastructure.persistence.repository.documents;

import com.gresk.modules.artist.infrastructure.persistence.entity.documents.DocumentExpiryAlertEntity;
import com.gresk.shared.domain.valueobject.IdentityDocumentType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DocumentExpiryAlertJpaRepository extends JpaRepository<DocumentExpiryAlertEntity, UUID> {
    List<DocumentExpiryAlertEntity> findByPromoterId(UUID promoterId);
    boolean existsByBandMemberIdAndDocumentTypeAndReadFalse(UUID bandMemberId, IdentityDocumentType documentType);
}
