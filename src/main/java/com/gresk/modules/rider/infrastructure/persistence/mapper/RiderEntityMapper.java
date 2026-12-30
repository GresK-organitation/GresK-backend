package com.gresk.modules.rider.infrastructure.persistence.mapper;

import com.gresk.modules.rider.domain.model.Rider;
import com.gresk.modules.rider.domain.model.RiderLineItem;
import com.gresk.modules.rider.domain.model.valueobject.EquipmentEquivalence;
import com.gresk.modules.rider.domain.model.valueobject.LineItemRequest;
import com.gresk.modules.rider.domain.model.valueobject.RiderSheet;
import com.gresk.modules.rider.domain.model.valueobject.SoundCheck;
import com.gresk.modules.rider.domain.model.valueobject.StaffMember;
import com.gresk.modules.rider.domain.model.valueobject.StageDimensions;
import com.gresk.modules.rider.infrastructure.persistence.entity.EquivalenceEmbeddable;
import com.gresk.modules.rider.infrastructure.persistence.entity.RiderEntity;
import com.gresk.modules.rider.infrastructure.persistence.entity.RiderLineItemEntity;
import com.gresk.modules.rider.infrastructure.persistence.entity.StaffMemberEmbeddable;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.RiderId;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RiderEntityMapper {

    public Rider toDomain(RiderEntity entity) {
        RiderSheet sheet = new RiderSheet(entity.getName(), new SoundCheck(entity.getSoundCheckDurationMinutes(), entity.getSoundCheckNotes()),
                entity.getStaff().stream().map(person -> new StaffMember(person.getRole(), person.getName())).toList(),
                new StageDimensions(entity.getStageWidthMeters(), entity.getStageDepthMeters(), entity.getStageMinHeightMeters(),
                        entity.getPowerOutlets(), entity.isHasDrumRiser()),
                entity.getStageElements() == null ? List.of() : entity.getStageElements(),
                entity.getAdditionalNotes(), entity.getHospitalityNotes());
        return Rider.reconstitute(RiderId.of(entity.getId()), ArtistId.of(entity.getArtistId()), PromoterId.of(entity.getPromoterId()), sheet,
                entity.getLineItems().stream().map(RiderEntityMapper::toDomain).toList(), entity.getStatus(), entity.isArchived(),
                entity.getShareToken(), entity.getCreatedAt(), entity.getUpdatedAt());
    }

    public RiderEntity toEntity(Rider rider) {
        RiderSheet sheet = rider.getSheet();
        StageDimensions stage = sheet.stageDimensions();
        RiderEntity entity = RiderEntity.builder()
                .id(rider.getId().value()).artistId(rider.getArtistId().value()).promoterId(rider.getPromoterId().value())
                .name(sheet.name()).status(rider.getStatus()).archived(rider.isArchived()).shareToken(rider.getShareToken())
                .soundCheckDurationMinutes(sheet.soundCheck().durationMinutes()).soundCheckNotes(sheet.soundCheck().notes())
                .stageWidthMeters(stage.widthMeters()).stageDepthMeters(stage.depthMeters()).stageMinHeightMeters(stage.minHeightMeters())
                .powerOutlets(stage.powerOutlets()).hasDrumRiser(stage.hasDrumRiser())
                .stageElements(sheet.stageElements().isEmpty() ? null : sheet.stageElements())
                .additionalNotes(sheet.additionalNotes()).hospitalityNotes(sheet.hospitalityNotes())
                .createdAt(rider.getCreatedAt()).updatedAt(rider.getUpdatedAt())
                .build();
        for (StaffMember person : sheet.staff()) {
            entity.getStaff().add(new StaffMemberEmbeddable(person.role(), person.name(), entity.getStaff().size()));
        }
        for (RiderLineItem item : rider.getLineItems()) entity.getLineItems().add(toEntity(item, entity, entity.getLineItems().size()));
        return entity;
    }

    private static RiderLineItem toDomain(RiderLineItemEntity entity) {
        return new RiderLineItem(entity.getId(), new LineItemRequest(entity.getCategory(), entity.getDescription(), entity.getQuantity(),
                entity.isRequired(), entity.getAttributes(), entity.getNotes()), entity.getFulfillmentSource(), toDomain(entity.getEquivalence()));
    }

    private static EquipmentEquivalence toDomain(EquivalenceEmbeddable saved) {
        return saved == null ? null : new EquipmentEquivalence(saved.getRequestedSpec(), saved.getProposedAlternative(), saved.getStatus(),
                saved.getProposedBy(), saved.getNotes(), saved.getProposedAt(), saved.getDecidedAt());
    }

    private static RiderLineItemEntity toEntity(RiderLineItem item, RiderEntity rider, int position) {
        LineItemRequest request = item.request();
        return RiderLineItemEntity.builder()
                .id(item.id()).rider(rider).position(position)
                .category(request.category()).description(request.description()).quantity(request.quantity()).required(request.required())
                .attributes(request.attributes().isEmpty() ? null : request.attributes()).notes(request.notes())
                .fulfillmentSource(item.fulfillmentSource()).equivalence(toEmbeddable(item.equivalence()))
                .build();
    }

    private static EquivalenceEmbeddable toEmbeddable(EquipmentEquivalence equivalence) {
        return equivalence == null ? null : new EquivalenceEmbeddable(equivalence.requestedSpec(), equivalence.proposedAlternative(),
                equivalence.status(), equivalence.proposedBy(), equivalence.notes(), equivalence.proposedAt(), equivalence.decidedAt());
    }
}
