package com.gresk.modules.event.application.usecase;

import com.gresk.modules.event.application.query.GetEventQuery;
import com.gresk.modules.event.domain.exception.EventNotFoundException;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.port.out.EventRepository;
import com.gresk.shared.domain.id.PromoterId;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GetEventUseCaseTest {

    private final EventRepository events = mock(EventRepository.class);
    private final GetEventUseCase useCase = new GetEventUseCase(events);

    @Test
    void unBorradorSoloLoVeSuPromotora() {
        String owner = UUID.randomUUID().toString();
        Event draft = Event.create("Aún sin anunciar", PromoterId.of(owner));
        String id = draft.getId().value().toString();
        when(events.findById(any())).thenReturn(Optional.of(draft));

        assertThat(useCase.execute(new GetEventQuery(id, owner))).isSameAs(draft);
        assertThatThrownBy(() -> useCase.execute(new GetEventQuery(id, null))).isInstanceOf(EventNotFoundException.class);
        assertThatThrownBy(() -> useCase.execute(new GetEventQuery(id, UUID.randomUUID().toString())))
                .isInstanceOf(EventNotFoundException.class);
    }
}
