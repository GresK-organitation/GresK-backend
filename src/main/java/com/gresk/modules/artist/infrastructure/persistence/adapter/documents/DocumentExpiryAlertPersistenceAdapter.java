package com.gresk.modules.artist.infrastructure.persistence.adapter.documents;

import com.gresk.modules.artist.domain.model.documents.DocumentExpiryAlert;
import com.gresk.modules.artist.domain.model.documents.DocumentExpiryAlertId;
import com.gresk.modules.artist.domain.model.roster.BandMemberId;
import com.gresk.modules.artist.domain.port.out.documents.DocumentExpiryAlertRepository;
import com.gresk.modules.artist.infrastructure.persistence.entity.documents.DocumentExpiryAlertEntity;
import com.gresk.modules.artist.infrastructure.persistence.mapper.documents.DocumentExpiryAlertEntityMapper;
import com.gresk.modules.artist.infrastructure.persistence.repository.documents.DocumentExpiryAlertJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.IdentityDocumentType;
import com.gresk.shared.infrastructure.persistence.Pages;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DocumentExpiryAlertPersistenceAdapter implements DocumentExpiryAlertRepository {

    private static final Sort UNREAD_AND_SOONEST_FIRST = Sort.by("read", "expiryDate", "id");

    private final DocumentExpiryAlertJpaRepository jpa;
    private final DocumentExpiryAlertEntityMapper mapper;

    @Override
    @Transactional
    public DocumentExpiryAlert save(DocumentExpiryAlert alert) {
        DocumentExpiryAlertEntity changed = mapper.toEntity(alert);
        DocumentExpiryAlertEntity saved = jpa.findById(changed.getId()).orElseGet(() -> jpa.save(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<DocumentExpiryAlert> findByIdAndPromoterId(DocumentExpiryAlertId id, PromoterId promoterId) {
        return jpa.findByIdAndPromoterId(id.value(), promoterId.value()).map(mapper::toDomain);
    }

    @Override
    public PageResult<DocumentExpiryAlert> findByPromoterId(PromoterId promoterId, PageQuery page) {
        return Pages.toResult(jpa.findByPromoterId(promoterId.value(), Pages.toPageable(page, UNREAD_AND_SOONEST_FIRST)), page,
                mapper::toDomain);
    }

    @Override
    public boolean existsFor(BandMemberId bandMemberId, IdentityDocumentType documentType, LocalDate expiryDate) {
        return jpa.existsByBandMemberIdAndDocumentTypeAndExpiryDate(bandMemberId.value(), documentType, expiryDate);
    }
}
