package com.gresk.modules.setlist.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.setlist.api.event.SetlistConfirmedEvent;
import com.gresk.modules.setlist.application.command.ConfirmSetlistCommand;
import com.gresk.modules.setlist.application.command.ProposeSetlistSongCommand;
import com.gresk.modules.setlist.application.command.UpvoteSetlistSongCommand;
import com.gresk.modules.setlist.domain.exception.SetlistNotFoundException;
import com.gresk.modules.setlist.domain.model.Setlist;
import com.gresk.modules.setlist.domain.model.SetlistSong;
import com.gresk.modules.setlist.domain.port.out.SetlistRepository;
import com.gresk.shared.domain.exception.NotFoundException;
import com.gresk.shared.domain.id.EventId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SetlistServicesTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID FAN = UUID.randomUUID();
    private static final UUID EVENT = UUID.randomUUID();
    private static final EventView EVENT_VIEW = new EventView(EVENT, PROMOTER, "Bolo", null, EventView.Status.PUBLISHED, null, Set.of(), null,
            null, new BigDecimal("10.00"), null, 0, null, null, List.of(), new EventView.Ratings(0, 0, 0, 0, 0, 0, 0));

    private final InMemorySetlists setlists = new InMemorySetlists();
    private final EventApi events = mock(EventApi.class);
    private final List<Object> published = new ArrayList<>();
    private final ProposeSetlistSongService propose = new ProposeSetlistSongService(setlists, events);
    private final UpvoteSetlistSongService upvote = new UpvoteSetlistSongService(setlists);
    private final ConfirmSetlistService confirm = new ConfirmSetlistService(setlists, events, published::add);
    private final GetSetlistService get = new GetSetlistService(setlists);

    private Setlist proposeSong() {
        when(events.get(EVENT)).thenReturn(EVENT_VIEW);
        return propose.execute(new ProposeSetlistSongCommand(EVENT, FAN, "Mourn", "Una", "spotify"));
    }

    @Test
    void laPrimeraPropuestaAbreElSetlist_yLasDemasSeSuman() {
        assertThat(get.execute(EVENT)).isEmpty();
        Setlist first = proposeSong();
        assertThat(proposeSong().getId()).isEqualTo(first.getId());
        assertThat(get.execute(EVENT)).get().extracting(setlist -> setlist.getSongs().size()).isEqualTo(2);
    }

    @Test
    void proponerParaUnEventoQueNoExiste_noAbreNada() {
        when(events.get(EVENT)).thenThrow(new NotFoundException("EVENT_NOT_FOUND", "No existe"));
        assertThatThrownBy(() -> propose.execute(new ProposeSetlistSongCommand(EVENT, FAN, "Mourn", "Una", null)))
                .isInstanceOf(NotFoundException.class);
        assertThat(get.execute(EVENT)).isEmpty();
    }

    @Test
    void votar() {
        SetlistSong song = proposeSong().getSongs().getFirst();
        Setlist voted = upvote.execute(new UpvoteSetlistSongCommand(EVENT, song.id().value(), FAN));
        assertThat(voted.getSongs().getFirst().upvotes()).isEqualTo(1);
        assertThatThrownBy(() -> upvote.execute(new UpvoteSetlistSongCommand(UUID.randomUUID(), song.id().value(), FAN)))
                .isInstanceOf(SetlistNotFoundException.class);
    }

    @Test
    void soloLaPromotoraDelConciertoLoConfirma() {
        UUID other = UUID.randomUUID();
        when(events.getOwned(EVENT, PROMOTER)).thenReturn(EVENT_VIEW);
        when(events.getOwned(EVENT, other)).thenThrow(new NotFoundException("EVENT_NOT_FOUND", "No existe"));

        assertThatThrownBy(() -> confirm.execute(new ConfirmSetlistCommand(EVENT, PROMOTER))).isInstanceOf(SetlistNotFoundException.class);
        Setlist setlist = proposeSong();
        assertThatThrownBy(() -> confirm.execute(new ConfirmSetlistCommand(EVENT, other))).isInstanceOf(NotFoundException.class);
        assertThat(published).isEmpty();
        confirm.execute(new ConfirmSetlistCommand(EVENT, PROMOTER));
        assertThat(published).containsExactly(new SetlistConfirmedEvent(setlist.getId().value(), EVENT, 1));
    }

    private static final class InMemorySetlists implements SetlistRepository {

        private final Map<EventId, Setlist> byEvent = new HashMap<>();

        @Override
        public Optional<Setlist> findByEvent(EventId eventId) {
            return Optional.ofNullable(byEvent.get(eventId));
        }

        @Override
        public Optional<Setlist> findByEventForUpdate(EventId eventId) {
            return findByEvent(eventId);
        }

        @Override
        public Setlist openForUpdate(EventId eventId) {
            return byEvent.computeIfAbsent(eventId, Setlist::openFor);
        }

        @Override
        public Setlist save(Setlist setlist) {
            byEvent.put(setlist.getEventId(), setlist);
            return setlist;
        }
    }
}
