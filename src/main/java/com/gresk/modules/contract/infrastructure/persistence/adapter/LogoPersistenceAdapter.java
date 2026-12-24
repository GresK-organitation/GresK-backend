package com.gresk.modules.contract.infrastructure.persistence.adapter;

import com.gresk.modules.contract.domain.model.valueobject.Logo;
import com.gresk.modules.contract.domain.port.out.LogoRepository;
import com.gresk.modules.contract.infrastructure.persistence.entity.LogoEntity;
import com.gresk.modules.contract.infrastructure.persistence.repository.LogoJpaRepository;
import com.gresk.shared.domain.id.PromoterId;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LogoPersistenceAdapter implements LogoRepository {

    private final EntityManager entityManager;
    private final LogoJpaRepository jpa;

    @Override
    @Transactional
    public void save(Logo logo) {
        entityManager.persist(new LogoEntity(logo.id(), logo.promoterId().value(), logo.content(), logo.contentType(), Instant.now()));
    }

    @Override
    public Optional<Logo> findById(UUID logoId) {
        return jpa.findById(logoId)
                .map(entity -> new Logo(entity.getId(), PromoterId.of(entity.getPromoterId()), entity.getContent(), entity.getContentType()));
    }
}
