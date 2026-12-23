package com.gresk.modules.rider.domain.model;

import com.gresk.modules.rider.api.RiderItemCategory;
import com.gresk.modules.rider.domain.exception.ChecklistEntryNotFoundException;
import com.gresk.modules.rider.domain.exception.RiderIncompleteException;
import com.gresk.modules.rider.domain.model.valueobject.ChecklistChanges;
import com.gresk.modules.rider.domain.model.valueobject.ChecklistEntry;
import com.gresk.modules.rider.domain.model.valueobject.LineItemRequest;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EventRiderChecklistTest {

    private final UUID artist = UUID.randomUUID();
    private final UUID promoter = UUID.randomUUID();
    private final Rider rider = Riders.published(artist, promoter, Riders.item(RiderItemCategory.SOUND_PA, "PA"),
            Riders.item(RiderItemCategory.CATERING, "Agua"), Riders.optional(RiderItemCategory.TRANSPORT, "Taxi"));
    private final EventRiderChecklist checklist = EventRiderChecklist.create(EventId.generate(), rider);

    private ChecklistEntry entry(String description) {
        return checklist.getItems().stream().filter(entry -> entry.description().equals(description)).findFirst().orElseThrow();
    }

    @Test
    void soloSeCrea_conUnRiderListo() {
        assertThatThrownBy(() -> EventRiderChecklist.create(EventId.generate(), Riders.draft(artist, promoter)))
                .isInstanceOf(RiderIncompleteException.class);
    }

    @Test
    void elProgreso_soloCuentaLoObligatorio() {
        checklist.toggleEntry(entry("Taxi").entryId(), null);
        assertThat(checklist.completionPercent()).isZero();
        checklist.toggleEntry(entry("PA").entryId(), "La sala");
        assertThat(checklist.completionPercent()).isEqualTo(50);
        assertThat(checklist.pendingCount()).isEqualTo(1);
        assertThat(entry("PA").confirmedNotes()).isEqualTo("La sala");

        checklist.toggleEntry(entry("PA").entryId(), null);
        assertThat(entry("PA").confirmed()).isFalse();
        assertThat(entry("PA").confirmedNotes()).isNull();
        assertThatThrownBy(() -> checklist.toggleEntry(UUID.randomUUID(), null)).isInstanceOf(ChecklistEntryNotFoundException.class);

        Rider onlyOptional = Riders.published(artist, promoter, Riders.optional(RiderItemCategory.DIET, "Vegano"));
        assertThat(EventRiderChecklist.create(EventId.generate(), onlyOptional).completionPercent()).isEqualTo(100);
    }

    @Test
    void elAviso_saleUnaVez_ySoloSiFaltaAlgoObligatorio() {
        assertThat(checklist.needsAlert()).isTrue();
        RiderAlert alert = RiderAlert.create(PromoterId.of(promoter), checklist, "Bolo");
        assertThat(alert.getMessage()).isEqualTo("El evento \"Bolo\" tiene 2 ítem(s) del rider sin confirmar en menos de 72h.");
        alert.markRead();
        assertThat(alert.isRead()).isTrue();
        checklist.markAlertSent();
        assertThat(checklist.needsAlert()).isFalse();
    }

    @Test
    void ponerloAlDia_conservaLoConfirmadoQueNoHaCambiado() {
        checklist.toggleEntry(entry("PA").entryId(), "ok");
        checklist.toggleEntry(entry("Agua").entryId(), "ok");
        assertThat(checklist.changesAgainst(rider)).isEqualTo(ChecklistChanges.NONE);

        UUID pa = rider.getLineItems().get(0).id();
        UUID water = rider.getLineItems().get(1).id();
        rider.updateLineItem(pa, Riders.optional(RiderItemCategory.SOUND_PA, "PA"));
        rider.updateLineItem(water, new LineItemRequest(RiderItemCategory.CATERING, "Agua", 12, true, null, null));
        rider.removeLineItem(rider.getLineItems().get(2).id());
        rider.addLineItem(Riders.item(RiderItemCategory.LIGHTING, "Luces"));

        ChecklistChanges changes = checklist.changesAgainst(rider);
        assertThat(changes.added()).containsExactly("Luces");
        assertThat(changes.changed()).containsExactly("PA", "Agua");
        assertThat(changes.removed()).containsExactly("Taxi");

        checklist.syncWith(rider);
        assertThat(checklist.getItems()).extracting(ChecklistEntry::description).containsExactly("PA", "Agua", "Luces");
        assertThat(entry("PA").confirmed()).as("solo ha pasado a opcional").isTrue();
        assertThat(entry("PA").required()).isFalse();
        assertThat(entry("Agua").confirmed()).as("se pide más").isFalse();
        assertThat(checklist.changesAgainst(rider)).isEqualTo(ChecklistChanges.NONE);
    }

    @Test
    void cambiarDeRider_emparejaPorLoQuePide_yExigeQueEsteListo() {
        checklist.toggleEntry(entry("Agua").entryId(), null);
        Rider other = rider.copy();
        assertThatThrownBy(() -> checklist.syncWith(other)).isInstanceOf(RiderIncompleteException.class);
        other.publish();
        checklist.syncWith(other);
        assertThat(checklist.getRiderId()).isEqualTo(other.getId());
        assertThat(entry("Agua").confirmed()).isTrue();

        other.setArchived(true);
        checklist.syncWith(other);
    }
}
