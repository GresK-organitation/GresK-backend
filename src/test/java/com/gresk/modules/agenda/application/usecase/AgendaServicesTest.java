package com.gresk.modules.agenda.application.usecase;

import com.gresk.modules.agenda.api.NewTask;
import com.gresk.modules.agenda.application.command.DeleteAgendaEntryCommand;
import com.gresk.modules.agenda.application.command.UpdateAgendaEntryCommand;
import com.gresk.modules.agenda.application.dto.AgendaItem;
import com.gresk.modules.agenda.application.dto.AgendaItemType;
import com.gresk.modules.agenda.application.query.AgendaViewQuery;
import com.gresk.modules.agenda.domain.exception.AgendaEntryNotFoundException;
import com.gresk.modules.agenda.domain.exception.OccurrenceDateRequiredException;
import com.gresk.modules.agenda.domain.model.AgendaEntry;
import com.gresk.modules.agenda.domain.model.valueobject.AgendaPeriod;
import com.gresk.modules.agenda.domain.model.valueobject.EntryDetails;
import com.gresk.modules.agenda.domain.model.valueobject.EntryType;
import com.gresk.modules.agenda.domain.model.valueobject.RecurrenceFrequency;
import com.gresk.modules.agenda.domain.model.valueobject.RecurrenceRule;
import com.gresk.modules.agenda.domain.model.valueobject.UpdateScope;
import com.gresk.modules.agenda.domain.port.out.AgendaEntryRepository;
import com.gresk.modules.agenda.domain.port.out.ReminderMailPort;
import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.promoter.api.PromoterApi;
import com.gresk.modules.promoter.api.PromoterView;
import com.gresk.shared.domain.id.PromoterId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionOperations;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AgendaServicesTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final PromoterId OWNER = PromoterId.of(PROMOTER);
    private static final Instant START = Instant.parse("2030-01-07T09:00:00Z");
    private static final AgendaPeriod WEEK = new AgendaPeriod(START, START.plus(7, ChronoUnit.DAYS));

    private final AgendaEntryRepository repository = mock(AgendaEntryRepository.class);
    private final OwnedAgendaEntries owned = new OwnedAgendaEntries(repository);
    private final EventApi events = mock(EventApi.class);

    @BeforeEach
    void setUp() {
        when(repository.save(any())).thenAnswer(call -> call.getArgument(0));
    }

    private static EntryDetails details(String title) {
        return EntryDetails.of(title, START, START.plusSeconds(3600), false);
    }

    private AgendaEntry stored(EntryType type, boolean daily) {
        AgendaEntry entry = AgendaEntry.create(OWNER, type, details("Original"),
                daily ? new RecurrenceRule(RecurrenceFrequency.DAILY, 1, null, null, null, null) : null);
        when(repository.findByIdAndPromoter(entry.getId(), OWNER)).thenReturn(Optional.of(entry));
        when(repository.findById(entry.getId())).thenReturn(Optional.of(entry));
        return entry;
    }

    @Test
    void addTask_creaUnaTareaDeLaPromotora_ySoloUnaPorId() {
        UUID id = UUID.randomUUID();
        AgendaApiService agenda = new AgendaApiService(repository);
        agenda.addTask(new NewTask(id, PROMOTER, "Contrato", "Firmado", START, "#2E7D32", "Contrato"));
        verify(repository).save(argThat(entry -> entry.getType() == EntryType.TASK && entry.getPromoterId().equals(OWNER)
                && entry.getDetails().label().equals("Contrato") && entry.getId().value().equals(id)));

        AgendaEntry added = stored(EntryType.TASK, false);
        agenda.addTask(new NewTask(added.getId().value(), PROMOTER, "Contrato", null, START, null, null));
        verify(repository, times(1)).save(any());
    }

    @Test
    void complete_deOtraPromotora_noExiste() {
        AgendaEntry task = stored(EntryType.TASK, false);
        var service = new CompleteTaskService(owned, repository);
        assertThatThrownBy(() -> service.execute(task.getId().value(), UUID.randomUUID())).isInstanceOf(AgendaEntryNotFoundException.class);
        assertThat(service.execute(task.getId().value(), PROMOTER).isCompleted()).isTrue();
        assertThat(new GetAgendaEntryService(owned).execute(task.getId().value(), PROMOTER)).isSameAs(task);
    }

    @Test
    void update_segunElAlcance() {
        var service = new UpdateAgendaEntryService(owned, repository);
        AgendaEntry series = stored(EntryType.TASK, true);
        UUID id = series.getId().value();
        Instant second = START.plus(1, ChronoUnit.DAYS);

        AgendaEntry one = service.execute(new UpdateAgendaEntryCommand(id, PROMOTER, UpdateScope.THIS_ONLY, second, details("Una")));
        assertThat(one.getSeriesId()).isEqualTo(series.getId());
        verify(repository).deleteReplacedOccurrences(series.getId(), AgendaPeriod.dayOf(second).from(), AgendaPeriod.dayOf(second).to());

        AgendaEntry rest = service.execute(new UpdateAgendaEntryCommand(id, PROMOTER, UpdateScope.THIS_AND_FOLLOWING, second, details("Resto")));
        assertThat(rest.getId()).isNotEqualTo(series.getId());
        assertThat(series.occurrences(WEEK)).containsExactly(START);

        AgendaEntry all = service.execute(new UpdateAgendaEntryCommand(id, PROMOTER, UpdateScope.THIS_AND_FOLLOWING, START, details("Todas")));
        assertThat(all).as("desde la primera es la serie entera").isSameAs(series);
        verify(repository).deleteReplacedOccurrences(series.getId(), Instant.EPOCH);
        assertThatThrownBy(() -> new UpdateAgendaEntryCommand(id, PROMOTER, UpdateScope.THIS_ONLY, null, details("X")))
                .isInstanceOf(OccurrenceDateRequiredException.class);
    }

    @Test
    void delete_segunElAlcance() {
        var service = new DeleteAgendaEntryService(owned, repository);
        AgendaEntry series = stored(EntryType.TASK, true);
        UUID id = series.getId().value();
        Instant second = START.plus(1, ChronoUnit.DAYS);

        service.execute(new DeleteAgendaEntryCommand(id, PROMOTER, UpdateScope.THIS_ONLY, second));
        verify(repository).save(argThat(AgendaEntry::isCancelled));
        service.execute(new DeleteAgendaEntryCommand(id, PROMOTER, UpdateScope.THIS_AND_FOLLOWING, second));
        assertThat(series.occurrences(WEEK)).containsExactly(START);
        verify(repository, never()).delete(any());
        service.execute(new DeleteAgendaEntryCommand(id, PROMOTER, UpdateScope.THIS_AND_FOLLOWING, START));
        service.execute(new DeleteAgendaEntryCommand(id, PROMOTER, UpdateScope.ALL, null));
        verify(repository, times(2)).delete(series.getId());
        assertThatThrownBy(() -> new DeleteAgendaEntryCommand(id, PROMOTER, UpdateScope.THIS_ONLY, null)).isInstanceOf(OccurrenceDateRequiredException.class);
    }

    @Test
    @DisplayName("La vista mezcla entradas, repeticiones y conciertos, sin las repeticiones cambiadas")
    void view_juntaYOrdena() {
        AgendaEntry series = stored(EntryType.TASK, true);
        AgendaEntry single = AgendaEntry.create(OWNER, EntryType.APPOINTMENT, details("Cita").with("Cita", START.plusSeconds(60), null), null);
        EventView concert = mock(EventView.class);
        when(concert.date()).thenReturn(START.plus(1, ChronoUnit.DAYS));
        when(repository.findSingle(OWNER, WEEK)).thenReturn(List.of(single));
        when(repository.findSeries(OWNER, WEEK)).thenReturn(List.of(series));
        when(repository.findReplacedOccurrences(any())).thenReturn(Map.of(series.getId(), List.of(START.plus(1, ChronoUnit.DAYS))));
        when(events.findByPromoter(PROMOTER, WEEK.from(), WEEK.to())).thenReturn(List.of(concert));
        var service = new GetAgendaViewService(repository, events);

        List<AgendaItem> all = service.execute(new AgendaViewQuery(PROMOTER, WEEK, null));
        assertThat(all).hasSize(8).isSortedAccordingTo(Comparator.comparing(AgendaItem::startAt));
        assertThat(all.get(2)).isInstanceOf(AgendaItem.Concert.class);
        assertThat(((AgendaItem.Entry) all.get(3)).endAt()).as("dura lo mismo que la primera").isEqualTo(all.get(3).startAt().plusSeconds(3600));
        assertThat(service.execute(new AgendaViewQuery(PROMOTER, WEEK, Set.of(AgendaItemType.GRESK_EVENT)))).hasSize(1);
        assertThat(service.execute(new AgendaViewQuery(PROMOTER, WEEK, Set.of(AgendaItemType.APPOINTMENT)))).hasSize(1);
    }

    @Test
    @DisplayName("Si un recordatorio no se puede enviar, no cuenta como enviado y los demás salen")
    void sendReminders_unoFalla_losDemasSalen() {
        AgendaEntry broken = stored(EntryType.REMINDER, false);
        AgendaEntry fine = stored(EntryType.REMINDER, false);
        when(repository.findDueReminders(any(), any(), anyInt())).thenReturn(List.of(broken, fine));
        PromoterApi promoters = mock(PromoterApi.class);
        when(promoters.find(PROMOTER)).thenReturn(Optional.of(new PromoterView(PROMOTER, "Sala", "sala@example.com", null, null, null, Set.of())));
        ReminderMailPort mail = mock(ReminderMailPort.class);
        doThrow(new IllegalStateException("SMTP")).when(mail).send(broken, "sala@example.com");

        new SendRemindersService(repository, promoters, mail, TransactionOperations.withoutTransaction()).execute();

        assertThat(broken.isReminderSent()).isFalse();
        assertThat(fine.isReminderSent()).isTrue();
        verify(repository).save(fine);
    }
}
