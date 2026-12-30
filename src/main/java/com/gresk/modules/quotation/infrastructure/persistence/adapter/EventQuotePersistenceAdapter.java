package com.gresk.modules.quotation.infrastructure.persistence.adapter;

import com.gresk.modules.quotation.domain.exception.EventQuoteAlreadyExistsException;
import com.gresk.modules.quotation.domain.model.EventQuote;
import com.gresk.modules.quotation.domain.port.out.EventQuoteRepository;
import com.gresk.modules.quotation.infrastructure.persistence.entity.EventQuoteEntity;
import com.gresk.modules.quotation.infrastructure.persistence.mapper.EventQuoteEntityMapper;
import com.gresk.modules.quotation.infrastructure.persistence.repository.EventQuoteJpaRepository;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventQuotePersistenceAdapter implements EventQuoteRepository {

    private final EventQuoteJpaRepository jpa;
    private final EventQuoteEntityMapper mapper;

    @Override
    @Transactional
    public EventQuote save(EventQuote quote) {
        EventQuoteEntity changed = mapper.toEntity(quote);
        EventQuoteEntity saved = jpa.findById(changed.getId()).orElseGet(() -> insert(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<EventQuote> findByEvent(EventId eventId, PromoterId promoterId) {
        return jpa.findByEventIdAndPromoterId(eventId.value(), promoterId.value()).map(mapper::toDomain);
    }

    /** Dos cotizaciones a la vez del mismo concierto pasan las dos la comprobación previa: aquí decide la clave única. */
    private EventQuoteEntity insert(EventQuoteEntity quote) {
        try {
            return jpa.saveAndFlush(quote);
        } catch (DataIntegrityViolationException e) {
            throw new EventQuoteAlreadyExistsException(quote.getEventId());
        }
    }
}
