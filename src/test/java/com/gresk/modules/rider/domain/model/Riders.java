package com.gresk.modules.rider.domain.model;

import com.gresk.modules.rider.api.RiderItemCategory;
import com.gresk.modules.rider.domain.model.valueobject.LineItemRequest;
import com.gresk.modules.rider.domain.model.valueobject.RiderSheet;
import com.gresk.modules.rider.domain.model.valueobject.SoundCheck;
import com.gresk.modules.rider.domain.model.valueobject.StaffMember;
import com.gresk.modules.rider.domain.model.valueobject.StageDimensions;
import com.gresk.modules.rider.domain.model.valueobject.StageElement;
import com.gresk.modules.rider.domain.model.valueobject.StageElementType;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Riders de ejemplo para los tests. */
public final class Riders {

    public static final StageDimensions STAGE = new StageDimensions(new BigDecimal("8"), new BigDecimal("6"), null, null, false);

    private Riders() {}

    public static LineItemRequest item(RiderItemCategory category, String description) {
        return new LineItemRequest(category, description, 1, true, Map.of("brand", "Fender"), "Nota");
    }

    public static LineItemRequest optional(RiderItemCategory category, String description) {
        return new LineItemRequest(category, description, 1, false, null, null);
    }

    /** Un borrador al que no le falta nada. */
    public static Rider draft(UUID artistId, UUID promoterId, LineItemRequest... items) {
        return Rider.create(ArtistId.of(artistId), PromoterId.of(promoterId),
                new RiderSheet("Gira", new SoundCheck(45, "Sin público"), List.of(new StaffMember("Voz", "Ana")), STAGE,
                        List.of(new StageElement(null, StageElementType.DRUM_KIT, 50.0, 20.0, null, null)), "Técnica", "Sin gluten"), List.of(items));
    }

    public static Rider published(UUID artistId, UUID promoterId, LineItemRequest... items) {
        Rider rider = draft(artistId, promoterId, items);
        rider.publish();
        return rider;
    }
}
