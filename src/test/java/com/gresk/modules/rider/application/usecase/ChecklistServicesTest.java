package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.rider.api.RiderItemCategory;
import com.gresk.modules.rider.application.dto.PendingRider;
import com.gresk.modules.rider.domain.exception.ChecklistAlreadyExistsException;
import com.gresk.modules.rider.domain.exception.ChecklistNotFoundException;
import com.gresk.modules.rider.domain.exception.RiderAlertNotFoundException;
import com.gresk.modules.rider.domain.exception.RiderNotFoundException;
import com.gresk.modules.rider.domain.model.EventRiderChecklist;
import com.gresk.modules.rider.domain.model.Rider;
import com.gresk.modules.rider.domain.model.RiderAlert;
import com.gresk.modules.rider.domain.model.Riders;
import com.gresk.modules.rider.domain.model.valueobject.ChecklistChanges;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.exception.NotFoundException;
import com.gresk.shared.domain.id.EventId;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionOperations;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ChecklistServicesTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID OTHER = UUID.randomUUID();
    private static final UUID ARTIST = UUID.randomUUID();

    private final InMemoryRiders riders = new InMemoryRiders();
    private final InMemoryChecklists checklists = new InMemoryChecklists();
    private final InMemoryRiderAlerts alerts = new InMemoryRiderAlerts();
    private final EventApi events = mock(EventApi.class);
    private final OwnedRiders ownedRiders = new OwnedRiders(riders);
    private final OwnedChecklists owned = new OwnedChecklists(checklists, events);
    private final LinkRiderToEventService link = new LinkRiderToEventService(ownedRiders, checklists, events);
    private final UUID event = UUID.randomUUID();
    private final Rider rider = riders.save(Riders.published(ARTIST, PROMOTER, Riders.item(RiderItemCategory.SOUND_PA, "PA"),
            Riders.item(RiderItemCategory.CATERING, "Agua")));

    private static EventView view(UUID id, String title, EventView.Status status, Instant date) {
        return new EventView(id, PROMOTER, title, null, status, date, Set.of(), null, null, new BigDecimal("10.00"), null, 0, null, null, List.of(ARTIST), null);
    }

    private static <T extends Throwable> void missing(org.assertj.core.api.ThrowableAssert.ThrowingCallable call, Class<T> type) {
        assertThatThrownBy(call).isInstanceOf(type);
    }

    @Test
    void vincular_creaElChecklistUnaVez() {
        assertThat(link.execute(event, rider.getId().value(), PROMOTER).getItems()).hasSize(2);
        missing(() -> link.execute(event, rider.getId().value(), PROMOTER), ChecklistAlreadyExistsException.class);
        missing(() -> link.execute(UUID.randomUUID(), rider.getId().value(), OTHER), RiderNotFoundException.class);
        when(events.getOwned(any(), eq(PROMOTER))).thenThrow(new NotFoundException("EVENT_NOT_FOUND", "x") {});
        missing(() -> link.execute(UUID.randomUUID(), rider.getId().value(), PROMOTER), NotFoundException.class);
    }

    @Test
    void confirmar_verLosCambios_yPonerloAlDia() {
        GetEventChecklistService get = new GetEventChecklistService(owned, riders);
        missing(() -> get.execute(event, PROMOTER), ChecklistNotFoundException.class);
        UUID entry = link.execute(event, rider.getId().value(), PROMOTER).getItems().getFirst().entryId();
        assertThat(new ToggleChecklistEntryService(owned, checklists).execute(event, entry, PROMOTER, "ok").completionPercent()).isEqualTo(50);

        rider.addLineItem(Riders.item(RiderItemCategory.LIGHTING, "Luces"));
        assertThat(get.execute(event, PROMOTER).changes().added()).containsExactly("Luces");
        UpdateChecklistService update = new UpdateChecklistService(owned, ownedRiders, checklists);
        assertThat(update.execute(event, null, PROMOTER).getItems()).hasSize(3);
        assertThat(get.execute(event, PROMOTER).changes()).isEqualTo(ChecklistChanges.NONE);

        Rider foreign = riders.save(Riders.published(ARTIST, OTHER, Riders.item(RiderItemCategory.DIET, "Vegano")));
        missing(() -> update.execute(event, foreign.getId().value(), PROMOTER), RiderNotFoundException.class);
        Rider other = rider.copy();
        other.publish();
        riders.save(other);
        assertThat(update.execute(event, other.getId().value(), PROMOTER).completionPercent()).as("lo confirmado sigue").isEqualTo(33);
    }

    @Test
    void pendientes_soloConciertosAnunciadosConAlgoObligatorioSinConfirmar() {
        Instant now = Instant.now();
        UUID later = UUID.randomUUID();
        UUID draft = UUID.randomUUID();
        UUID done = UUID.randomUUID();
        for (UUID id : List.of(event, later, draft, done)) link.execute(id, rider.getId().value(), PROMOTER);
        checklists.findByEvent(new EventId(done)).ifPresent(list -> list.getItems().forEach(entry -> list.toggleEntry(entry.entryId(), null)));
        when(events.findByPromoter(eq(PROMOTER), any(), any())).thenReturn(List.of(
                view(later, "Después", EventView.Status.SOLD_OUT, now.plusSeconds(900)), view(event, "Antes", EventView.Status.PUBLISHED, now.plusSeconds(60)),
                view(draft, "Borrador", EventView.Status.DRAFT, now.plusSeconds(60)), view(done, "Hecho", EventView.Status.PUBLISHED, now.plusSeconds(60))));

        List<PendingRider> pending = new GetPendingRidersService(checklists, riders, events).execute(PROMOTER);
        assertThat(pending).extracting(PendingRider::eventTitle).containsExactly("Antes", "Después");
        assertThat(pending.getFirst()).satisfies(first -> {
            assertThat(first.riderName()).isEqualTo("Gira");
            assertThat(first.unconfirmedRequiredCount()).isEqualTo(2);
            assertThat(first.totalRequiredCount()).isEqualTo(2);
        });
    }

    @Test
    void avisos_unoPorConcierto_yUnFalloNoParaALosDemas() {
        UUID broken = UUID.randomUUID();
        link.execute(event, rider.getId().value(), PROMOTER);
        link.execute(broken, rider.getId().value(), PROMOTER);
        when(events.findAnnounced(any(), any())).thenReturn(List.of(view(UUID.randomUUID(), "Sin checklist", EventView.Status.PUBLISHED, Instant.now()),
                view(broken, "Falla", EventView.Status.PUBLISHED, Instant.now()), view(event, "Bolo", EventView.Status.PUBLISHED, Instant.now())));
        InMemoryChecklists failing = new InMemoryChecklists() {
            @Override
            public Optional<EventRiderChecklist> findByEvent(EventId id) {
                if (id.value().equals(broken)) throw new IllegalStateException("sin conexión");
                return checklists.findByEvent(id);
            }
        };
        SendRiderAlertsService send = new SendRiderAlertsService(failing, alerts, events, TransactionOperations.withoutTransaction());
        send.execute();
        send.execute();

        List<RiderAlert> unread = new GetRiderAlertsService(alerts).execute(PROMOTER, PageQuery.first(10)).content();
        assertThat(unread).singleElement().satisfies(alert -> assertThat(alert.getMessage()).contains("Bolo"));
        MarkRiderAlertReadService read = new MarkRiderAlertReadService(alerts);
        UUID alert = unread.getFirst().getId().value();
        missing(() -> read.execute(alert, OTHER), RiderAlertNotFoundException.class);
        assertThat(read.execute(alert, PROMOTER).isRead()).isTrue();
        assertThat(new GetRiderAlertsService(alerts).execute(PROMOTER, PageQuery.first(10)).content()).isEmpty();
    }
}
