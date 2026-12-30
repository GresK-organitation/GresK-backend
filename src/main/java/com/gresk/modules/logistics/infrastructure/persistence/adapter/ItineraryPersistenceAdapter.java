package com.gresk.modules.logistics.infrastructure.persistence.adapter;

import com.gresk.modules.logistics.domain.exception.ItineraryAlreadyExistsException;
import com.gresk.modules.logistics.domain.model.Itinerary;
import com.gresk.modules.logistics.domain.model.ItineraryId;
import com.gresk.modules.logistics.domain.model.TourId;
import com.gresk.modules.logistics.domain.port.out.ItineraryRepository;
import com.gresk.modules.logistics.infrastructure.persistence.entity.ItineraryEntity;
import com.gresk.modules.logistics.infrastructure.persistence.mapper.ItineraryEntityMapper;
import com.gresk.modules.logistics.infrastructure.persistence.repository.ItineraryJpaRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ItineraryPersistenceAdapter implements ItineraryRepository {

    private final ItineraryJpaRepository jpa;
    private final ItineraryEntityMapper mapper;

    @Override
    @Transactional
    public Itinerary save(Itinerary itinerary) {
        ItineraryEntity changed = mapper.toEntity(itinerary);
        ItineraryEntity saved = jpa.findById(changed.getId()).orElseGet(() -> insert(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Itinerary> findById(ItineraryId id, PromoterId promoterId) {
        return jpa.findByIdAndPromoterId(id.value(), promoterId.value()).map(mapper::toDomain);
    }

    @Override
    public Optional<Itinerary> findByTour(TourId tourId, PromoterId promoterId) {
        return jpa.findByTourIdAndPromoterId(tourId.value(), promoterId.value()).map(mapper::toDomain);
    }

    /** Dos altas a la vez para la misma gira pasan las dos la comprobación previa: aquí decide la clave única. */
    private ItineraryEntity insert(ItineraryEntity itinerary) {
        try {
            return jpa.saveAndFlush(itinerary);
        } catch (DataIntegrityViolationException e) {
            throw new ItineraryAlreadyExistsException(itinerary.getTourId());
        }
    }
}
