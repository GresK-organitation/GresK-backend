package com.gresk.modules.event.application.usecase;

import com.gresk.modules.event.api.EventRatingApi;
import com.gresk.modules.event.domain.exception.EventNotFoundException;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.EventScores;
import com.gresk.modules.event.domain.port.out.EventRepository;
import com.gresk.shared.domain.id.EventId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.function.Consumer;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class EventRatingService implements EventRatingApi {

    private final EventRepository events;

    @Override
    public void addRating(UUID eventId, Scores scores) {
        change(eventId, event -> event.addRating(toDomain(scores)));
    }

    @Override
    public void changeRating(UUID eventId, Scores before, Scores after) {
        change(eventId, event -> event.changeRating(toDomain(before), toDomain(after)));
    }

    private void change(UUID eventId, Consumer<Event> change) {
        Event event = events.findByIdForUpdate(new EventId(eventId)).orElseThrow(() -> new EventNotFoundException(eventId));
        change.accept(event);
        events.save(event);
    }

    private static EventScores toDomain(Scores scores) {
        return new EventScores(scores.overall(), scores.artist(), scores.sound(), scores.ambience(), scores.venue(), scores.setlist());
    }
}
