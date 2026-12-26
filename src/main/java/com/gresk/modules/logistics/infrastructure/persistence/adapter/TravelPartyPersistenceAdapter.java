package com.gresk.modules.logistics.infrastructure.persistence.adapter;

import com.gresk.modules.logistics.domain.exception.TravelPartyAlreadyExistsException;
import com.gresk.modules.logistics.domain.model.TourId;
import com.gresk.modules.logistics.domain.model.TravelParty;
import com.gresk.modules.logistics.domain.model.TravelPartyId;
import com.gresk.modules.logistics.domain.port.out.TravelPartyRepository;
import com.gresk.modules.logistics.infrastructure.persistence.entity.TravelPartyEntity;
import com.gresk.modules.logistics.infrastructure.persistence.mapper.TravelPartyEntityMapper;
import com.gresk.modules.logistics.infrastructure.persistence.repository.TravelPartyJpaRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TravelPartyPersistenceAdapter implements TravelPartyRepository {

    private final TravelPartyJpaRepository jpa;
    private final TravelPartyEntityMapper mapper;

    @Override
    @Transactional
    public TravelParty save(TravelParty travelParty) {
        TravelPartyEntity changed = mapper.toEntity(travelParty);
        TravelPartyEntity saved = jpa.findById(changed.getId()).orElseGet(() -> insert(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<TravelParty> findById(TravelPartyId id, PromoterId promoterId) {
        return jpa.findByIdAndPromoterId(id.value(), promoterId.value()).map(mapper::toDomain);
    }

    @Override
    public Optional<TravelParty> findByTour(TourId tourId, PromoterId promoterId) {
        return jpa.findByTourIdAndPromoterId(tourId.value(), promoterId.value()).map(mapper::toDomain);
    }

    @Override
    @Transactional
    public int deleteNeedsOfToursEndedBy(LocalDate date) {
        return jpa.deleteNeedsOfToursEndedBy(date);
    }

    /** Dos altas a la vez para la misma gira pasan las dos la comprobación previa: aquí decide la clave única. */
    private TravelPartyEntity insert(TravelPartyEntity travelParty) {
        try {
            return jpa.saveAndFlush(travelParty);
        } catch (DataIntegrityViolationException e) {
            throw new TravelPartyAlreadyExistsException(travelParty.getTourId());
        }
    }
}
