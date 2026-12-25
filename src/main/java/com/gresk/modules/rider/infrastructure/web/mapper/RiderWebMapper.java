package com.gresk.modules.rider.infrastructure.web.mapper;

import com.gresk.modules.rider.domain.model.Rider;
import com.gresk.modules.rider.domain.model.RiderLineItem;
import com.gresk.modules.rider.domain.model.valueobject.EquipmentEquivalence;
import com.gresk.modules.rider.domain.model.valueobject.LineItemRequest;
import com.gresk.modules.rider.domain.model.valueobject.RiderSheet;
import com.gresk.modules.rider.domain.model.valueobject.StageDimensions;
import com.gresk.modules.rider.infrastructure.web.dto.PublicRiderResponse;
import com.gresk.modules.rider.infrastructure.web.dto.PublicRiderResponse.PublicLineItemResponse;
import com.gresk.modules.rider.infrastructure.web.dto.RiderLineItemResponse;
import com.gresk.modules.rider.infrastructure.web.dto.RiderLineItemResponse.EquivalenceResponse;
import com.gresk.modules.rider.infrastructure.web.dto.RiderResponse;
import com.gresk.modules.rider.infrastructure.web.dto.StaffMemberResponse;
import com.gresk.modules.rider.infrastructure.web.dto.StageDimensionsResponse;
import com.gresk.modules.rider.infrastructure.web.dto.StageElementResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RiderWebMapper {

    public RiderResponse toResponse(Rider rider) {
        RiderSheet sheet = rider.getSheet();
        return new RiderResponse(rider.getId().value(), rider.getArtistId().value(), rider.getPromoterId().value(), sheet.name(),
                rider.getStatus(), rider.getShareToken(), sheet.soundCheck().durationMinutes(), sheet.soundCheck().notes(),
                toResponse(sheet.stageDimensions()), toElements(sheet), toStaff(sheet),
                rider.getLineItems().stream().map(this::toResponse).toList(), sheet.additionalNotes(), sheet.hospitalityNotes(),
                rider.isArchived(), rider.getCreatedAt(), rider.getUpdatedAt());
    }

    public PublicRiderResponse toPublicResponse(Rider rider) {
        RiderSheet sheet = rider.getSheet();
        return new PublicRiderResponse(sheet.name(), rider.getStatus(), sheet.soundCheck().durationMinutes(), sheet.soundCheck().notes(),
                toResponse(sheet.stageDimensions()), toElements(sheet), toStaff(sheet),
                rider.getLineItems().stream().map(RiderWebMapper::toPublicItem).toList(), sheet.additionalNotes(), sheet.hospitalityNotes(),
                rider.getUpdatedAt());
    }

    public RiderLineItemResponse toResponse(RiderLineItem item) {
        LineItemRequest request = item.request();
        return new RiderLineItemResponse(item.id(), request.category(), request.description(), request.quantity(), request.required(),
                request.attributes(), item.fulfillmentSource(), toResponse(item.equivalence()), request.notes());
    }

    private static PublicLineItemResponse toPublicItem(RiderLineItem item) {
        LineItemRequest request = item.request();
        EquipmentEquivalence equivalence = item.equivalence();
        return new PublicLineItemResponse(item.id(), request.category(), request.description(), request.quantity(), request.required(),
                request.attributes(), equivalence != null && equivalence.isApproved() ? equivalence.proposedAlternative() : null, request.notes());
    }

    private static EquivalenceResponse toResponse(EquipmentEquivalence equivalence) {
        return equivalence == null ? null : new EquivalenceResponse(equivalence.requestedSpec(), equivalence.proposedAlternative(),
                equivalence.status(), equivalence.proposedBy(), equivalence.notes(), equivalence.proposedAt(), equivalence.decidedAt());
    }

    private static StageDimensionsResponse toResponse(StageDimensions stage) {
        return stage.equals(StageDimensions.UNSPECIFIED) ? null : new StageDimensionsResponse(stage.widthMeters(), stage.depthMeters(),
                stage.minHeightMeters(), stage.powerOutlets(), stage.hasDrumRiser());
    }

    private static List<StageElementResponse> toElements(RiderSheet sheet) {
        return sheet.stageElements().stream().map(element -> new StageElementResponse(element.elementId(), element.type(), element.xPercent(),
                element.yPercent(), element.rotationDegrees(), element.label())).toList();
    }

    private static List<StaffMemberResponse> toStaff(RiderSheet sheet) {
        return sheet.staff().stream().map(person -> new StaffMemberResponse(person.role(), person.name())).toList();
    }
}
