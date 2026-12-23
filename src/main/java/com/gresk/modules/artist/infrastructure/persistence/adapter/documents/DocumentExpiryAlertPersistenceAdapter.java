package com.gresk.modules.artist.infrastructure.persistence.adapter.documents;

import com.gresk.modules.artist.domain.model.documents.DocumentExpiryAlert;
import com.gresk.modules.artist.domain.model.documents.DocumentExpiryAlertId;
import com.gresk.modules.artist.domain.model.roster.BandMemberId;
import com.gresk.modules.artist.domain.port.out.documents.DocumentExpiryAlertRepository;
import com.gresk.modules.artist.infrastructure.persistence.mapper.documents.DocumentExpiryAlertEntityMapper;
import com.gresk.modules.artist.infrastructure.persistence.repository.documents.DocumentExpiryAlertJpaRepository;
import com.gresk.shared.domain.valueobject.IdentityDocumentType;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DocumentExpiryAlertPersistenceAdapter implements DocumentExpiryAlertRepository {

    private final DocumentExpiryAlertJpaRepository jpaRepository;
    private final DocumentExpiryAlertEntityMapper        mapper;

    @Override
    @Transactional
    public DocumentExpiryAlert save(DocumentExpiryAlert alert) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(alert)));
    }

    @Override
    public Optional<DocumentExpiryAlert> findById(DocumentExpiryAlertId id) {
        return jpaRepository.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public List<DocumentExpiryAlert> findAllByPromoterId(PromoterId promoterId) {
        return jpaRepository.findByPromoterId(promoterId.value()).stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean existsUnreadFor(BandMemberId bandMemberId, IdentityDocumentType documentType) {
        return jpaRepository.existsByBandMemberIdAndDocumentTypeAndReadFalse(bandMemberId.value(), documentType);
    }
}
