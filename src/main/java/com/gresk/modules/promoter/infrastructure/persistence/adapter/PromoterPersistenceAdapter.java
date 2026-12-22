package com.gresk.modules.promoter.infrastructure.persistence.adapter;

import com.gresk.modules.promoter.domain.model.Promoter;
import com.gresk.modules.promoter.domain.port.out.PromoterRepository;
import com.gresk.modules.promoter.infrastructure.persistence.entity.PromoterEntity;
import com.gresk.modules.promoter.infrastructure.persistence.mapper.PromoterEntityMapper;
import com.gresk.modules.promoter.infrastructure.persistence.repository.PromoterJpaRepository;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Address;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PromoterPersistenceAdapter implements PromoterRepository {

    private final PromoterJpaRepository jpa;
    private final PromoterEntityMapper mapper;

    @Override
    public Optional<Promoter> findById(PromoterId id) {
        return jpa.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public boolean existsById(PromoterId id) {
        return jpa.existsById(id.value());
    }

    @Override
    @Transactional
    public void save(Promoter promoter) {
        Optional<PromoterEntity> existing = jpa.findById(promoter.getId().value());
        if (existing.isEmpty()) {
            jpa.save(mapper.toEntity(promoter));
            return;
        }
        Address address = promoter.getAddress();
        existing.get().updateProfile(promoter.getName().value(), promoter.getDescription().value(), address.city().value(),
                address.country(), address.street(), promoter.getMusicalGenres());
        existing.get().updateLogo(promoter.getLogoAssetId().value());
    }
}
