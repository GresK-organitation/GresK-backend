package com.gresk.modules.rider.domain.model;

import com.gresk.modules.rider.api.FulfillmentSource;
import com.gresk.modules.rider.api.RiderItemCategory;
import com.gresk.modules.rider.domain.exception.InvalidRiderDataException;
import com.gresk.modules.rider.domain.exception.RiderAlreadyPublishedException;
import com.gresk.modules.rider.domain.exception.RiderIncompleteException;
import com.gresk.modules.rider.domain.exception.RiderLineItemNotFoundException;
import com.gresk.modules.rider.domain.exception.SubstitutionAlreadyDecidedException;
import com.gresk.modules.rider.domain.exception.SubstitutionNotProposedException;
import com.gresk.modules.rider.domain.model.valueobject.EquipmentEquivalence.ProposedBy;
import com.gresk.modules.rider.domain.model.valueobject.LineItemRequest;
import com.gresk.modules.rider.domain.model.valueobject.RiderSheet;
import com.gresk.modules.rider.domain.model.valueobject.SoundCheck;
import com.gresk.modules.rider.domain.model.valueobject.StaffMember;
import com.gresk.modules.rider.domain.model.valueobject.StageElement;
import com.gresk.modules.rider.domain.model.valueobject.StageElementType;
import com.gresk.modules.rider.domain.model.valueobject.SubstitutionStatus;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RiderTest {

    private final Rider rider = Riders.draft(UUID.randomUUID(), UUID.randomUUID(), Riders.item(RiderItemCategory.BACKLINE, "Ampli"),
            Riders.item(RiderItemCategory.CATERING, "Agua"));
    private final UUID ampli = rider.getLineItems().getFirst().id();

    private RiderLineItem ampli() {
        return rider.getLineItems().getFirst();
    }

    @Test
    void publicar_pideItems_yMedidasSiHayAlgoTecnico() {
        Rider empty = Riders.draft(UUID.randomUUID(), UUID.randomUUID());
        assertThatThrownBy(empty::publish).isInstanceOf(RiderIncompleteException.class).hasMessageContaining("ítem");

        rider.update(RiderSheet.named("Sin medidas"));
        assertThatThrownBy(rider::publish).isInstanceOf(RiderIncompleteException.class).hasMessageContaining("escenario");
        rider.removeLineItem(ampli);
        rider.publish();
        assertThat(rider.getStatus()).isEqualTo(RiderStatus.PUBLISHED);
        assertThatThrownBy(rider::publish).isInstanceOf(RiderAlreadyPublishedException.class);
    }

    @Test
    void paraUnConcierto_tieneQueEstarListoYSinArchivar() {
        assertThatThrownBy(rider::requireReadyForEvent).isInstanceOf(RiderIncompleteException.class);
        rider.publish();
        rider.requireReadyForEvent();
        rider.setArchived(true);
        assertThatThrownBy(rider::requireReadyForEvent).isInstanceOf(RiderIncompleteException.class);
    }

    @Test
    void laAlternativa_seDecideUnaVez_ySePierdeSiSePideOtraCosa() {
        assertThatThrownBy(() -> rider.decideSubstitution(ampli, true)).isInstanceOf(SubstitutionNotProposedException.class);
        rider.proposeSubstitution(ampli, "Vox", ProposedBy.PROMOTER, null);
        assertThat(ampli().equivalence().requestedSpec()).isEqualTo("Ampli");
        assertThat(ampli().equivalence().isApproved()).isFalse();
        rider.decideSubstitution(ampli, true);
        assertThat(ampli().equivalence().isApproved()).isTrue();
        assertThatThrownBy(() -> rider.decideSubstitution(ampli, false)).isInstanceOf(SubstitutionAlreadyDecidedException.class);

        rider.setFulfillment(ampli, FulfillmentSource.VENUE_STOCK);
        rider.updateLineItem(ampli, Riders.optional(RiderItemCategory.BACKLINE, "Ampli"));
        assertThat(ampli().equivalence()).isNotNull();
        rider.updateLineItem(ampli, Riders.item(RiderItemCategory.BACKLINE, "Ampli de bajo"));
        assertThat(ampli().equivalence()).isNull();
        assertThat(ampli().fulfillmentSource()).isEqualTo(FulfillmentSource.VENUE_STOCK);

        rider.proposeSubstitution(ampli, "Otro", ProposedBy.ARTIST_MANAGEMENT, "n");
        rider.decideSubstitution(ampli, false);
        assertThat(ampli().equivalence().status()).isEqualTo(SubstitutionStatus.REJECTED);
    }

    @Test
    void unItemQueNoEsSuyo_noSeEncuentra() {
        UUID other = UUID.randomUUID();
        assertThatThrownBy(() -> rider.removeLineItem(other)).isInstanceOf(RiderLineItemNotFoundException.class);
        assertThatThrownBy(() -> rider.setFulfillment(other, FulfillmentSource.VENUE_STOCK)).isInstanceOf(RiderLineItemNotFoundException.class);
        assertThat(rider.getLineItems()).hasSize(2);
    }

    @Test
    void laCopia_pideLoMismo_yNoHeredaNadaResuelto() {
        rider.publish();
        rider.setFulfillment(ampli, FulfillmentSource.VENUE_STOCK);
        rider.proposeSubstitution(ampli, "Vox", ProposedBy.PROMOTER, null);
        String token = rider.generateShareToken();
        assertThat(rider.generateShareToken()).isEqualTo(token);

        Rider copy = rider.copy();
        assertThat(copy.getSheet().name()).isEqualTo("Gira (copia)");
        assertThat(copy.getSheet().staff()).isEqualTo(rider.getSheet().staff());
        assertThat(copy.getStatus()).isEqualTo(RiderStatus.DRAFT);
        assertThat(copy.getShareToken()).isNull();
        assertThat(copy.getLineItems()).extracting(RiderLineItem::request).isEqualTo(rider.getLineItems().stream().map(RiderLineItem::request).toList());
        assertThat(copy.getLineItems()).allSatisfy(item -> {
            assertThat(item.fulfillmentSource()).isEqualTo(FulfillmentSource.UNRESOLVED);
            assertThat(item.equivalence()).isNull();
            assertThat(item.id()).isNotEqualTo(ampli);
        });
        assertThat(RiderSheet.named("x".repeat(255)).copy().name()).hasSize(255).endsWith(" (copia)");
    }

    @Test
    void losDatosNoValidos_seRechazan() {
        assertThatThrownBy(() -> new LineItemRequest(null, "a", 1, true, null, null)).isInstanceOf(InvalidRiderDataException.class);
        assertThatThrownBy(() -> new LineItemRequest(RiderItemCategory.DIET, " ", 1, true, null, null)).isInstanceOf(InvalidRiderDataException.class);
        assertThatThrownBy(() -> new LineItemRequest(RiderItemCategory.DIET, "a", 0, true, null, null)).isInstanceOf(InvalidRiderDataException.class);
        assertThatThrownBy(() -> new SoundCheck(-1, null)).isInstanceOf(InvalidRiderDataException.class);
        assertThatThrownBy(() -> new StaffMember("Voz", "")).isInstanceOf(InvalidRiderDataException.class);
        assertThatThrownBy(() -> new StageElement(null, null, 1.0, 1.0, 0, null)).isInstanceOf(InvalidRiderDataException.class);
        assertThatThrownBy(() -> new StageElement(null, StageElementType.PIANO, 101.0, 1.0, 0, null)).isInstanceOf(InvalidRiderDataException.class);
        assertThatThrownBy(() -> RiderSheet.named(" ")).isInstanceOf(InvalidRiderDataException.class);
        assertThatThrownBy(() -> rider.proposeSubstitution(ampli, " ", ProposedBy.PROMOTER, null)).isInstanceOf(InvalidRiderDataException.class);
        Map<String, String> attributes = new HashMap<>();
        attributes.put("brand", null);
        assertThat(new LineItemRequest(RiderItemCategory.DIET, "a", 1, true, attributes, null).attributes()).isEmpty();
    }

    @Test
    void lasPlantillas_seBuscanPorSuClave_ySePuedenPublicar() {
        assertThat(RiderTemplate.find("Rock-Band")).contains(RiderTemplate.ROCK_BAND);
        assertThat(RiderTemplate.find("otra")).isEmpty();
        assertThat(RiderTemplate.find(null)).isEmpty();
        for (RiderTemplate template : RiderTemplate.values()) {
            Rider created = Rider.create(rider.getArtistId(), rider.getPromoterId(), template.sheet("Nuevo"), template.getItems());
            created.publish();
            assertThat(created.getSheet().soundCheck().isUnspecified()).isFalse();
        }
    }

    @Test
    void lasCategorias_sonTecnicasODeHospitalidad_menosOtros() {
        assertThat(RiderItemCategory.OTHER.isTechnical() || RiderItemCategory.OTHER.isHospitality()).isFalse();
        assertThat(RiderItemCategory.STAGE.isTechnical()).isTrue();
        assertThat(RiderItemCategory.TRANSPORT.isHospitality()).isTrue();
    }
}
