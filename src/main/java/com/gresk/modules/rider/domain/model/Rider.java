package com.gresk.modules.rider.domain.model;

import com.gresk.modules.rider.api.FulfillmentSource;
import com.gresk.modules.rider.domain.exception.RiderAlreadyPublishedException;
import com.gresk.modules.rider.domain.exception.RiderIncompleteException;
import com.gresk.modules.rider.domain.exception.RiderLineItemNotFoundException;
import com.gresk.modules.rider.domain.model.valueobject.EquipmentEquivalence;
import com.gresk.modules.rider.domain.model.valueobject.LineItemRequest;
import com.gresk.modules.rider.domain.model.valueobject.RiderSheet;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.RiderId;
import com.gresk.shared.domain.share.Shareable;
import lombok.Getter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.UnaryOperator;
import java.util.stream.IntStream;

/**
 * Lo que un artista necesita para tocar: equipo, escenario, prueba de sonido y hospitalidad. Se prepara una vez y se reutiliza en
 * cada concierto, donde se confirma con un {@link EventRiderChecklist}.
 */
@Getter
public final class Rider implements Shareable {

    private final RiderId id;
    private final ArtistId artistId;
    private final PromoterId promoterId;
    private final Instant createdAt;
    private final List<RiderLineItem> lineItems;
    private RiderSheet sheet;
    private RiderStatus status;
    private boolean archived;
    private String shareToken;
    private Instant updatedAt;

    private Rider(RiderId id, ArtistId artistId, PromoterId promoterId, RiderSheet sheet, List<RiderLineItem> lineItems,
                  RiderStatus status, boolean archived, String shareToken, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.artistId = artistId;
        this.promoterId = promoterId;
        this.sheet = sheet;
        this.lineItems = new ArrayList<>(lineItems);
        this.status = status;
        this.archived = archived;
        this.shareToken = shareToken;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Rider create(ArtistId artistId, PromoterId promoterId, RiderSheet sheet, List<LineItemRequest> items) {
        Instant now = Instant.now();
        return new Rider(RiderId.generate(), artistId, promoterId, sheet, items.stream().map(RiderLineItem::of).toList(),
                RiderStatus.DRAFT, false, null, now, now);
    }

    public static Rider reconstitute(RiderId id, ArtistId artistId, PromoterId promoterId, RiderSheet sheet, List<RiderLineItem> lineItems,
                                     RiderStatus status, boolean archived, String shareToken, Instant createdAt, Instant updatedAt) {
        return new Rider(id, artistId, promoterId, sheet, lineItems, status, archived, shareToken, createdAt, updatedAt);
    }

    /** Un borrador nuevo que pide lo mismo, sin nada resuelto ni compartido. */
    public Rider copy() {
        return create(artistId, promoterId, sheet.copy(), lineItems.stream().map(RiderLineItem::request).toList());
    }

    public void update(RiderSheet sheet) {
        this.sheet = sheet;
        touch();
    }

    /** Lo da por listo. Necesita algún ítem y, si pide algo técnico, el ancho y el fondo del escenario. */
    public void publish() {
        if (status == RiderStatus.PUBLISHED) throw new RiderAlreadyPublishedException();
        if (lineItems.isEmpty()) throw new RiderIncompleteException("añade al menos un ítem");
        boolean needsStage = lineItems.stream().anyMatch(item -> item.request().category().isTechnical());
        if (needsStage && !sheet.stageDimensions().hasFloorArea()) {
            throw new RiderIncompleteException("indica el ancho y el fondo del escenario");
        }
        this.status = RiderStatus.PUBLISHED;
        touch();
    }

    /** Archivar lo retira de las listas sin borrarlo: los checklists que lo usan siguen funcionando. */
    public void setArchived(boolean archived) {
        this.archived = archived;
        touch();
    }

    public void requireReadyForEvent() {
        if (status != RiderStatus.PUBLISHED || archived) {
            throw new RiderIncompleteException("márcalo como listo antes de vincularlo a un show");
        }
    }

    // ── Ítems ────────────────────────────────────────────────────────────────

    public List<RiderLineItem> getLineItems() {
        return List.copyOf(lineItems);
    }

    public RiderLineItem addLineItem(LineItemRequest request) {
        RiderLineItem item = RiderLineItem.of(request);
        lineItems.add(item);
        touch();
        return item;
    }

    /** Conserva el id del ítem y quién lo pone. */
    public void updateLineItem(UUID itemId, LineItemRequest request) {
        change(itemId, item -> item.change(request));
    }

    public void removeLineItem(UUID itemId) {
        lineItems.remove(indexOf(itemId));
        touch();
    }

    public void setFulfillment(UUID itemId, FulfillmentSource source) {
        change(itemId, item -> item.fulfilledBy(source));
    }

    public void proposeSubstitution(UUID itemId, String alternative, EquipmentEquivalence.ProposedBy proposedBy, String notes) {
        change(itemId, item -> item.propose(alternative, proposedBy, notes));
    }

    public void decideSubstitution(UUID itemId, boolean approve) {
        change(itemId, item -> item.decide(approve));
    }

    private void change(UUID itemId, UnaryOperator<RiderLineItem> change) {
        int index = indexOf(itemId);
        lineItems.set(index, change.apply(lineItems.get(index)));
        touch();
    }

    private int indexOf(UUID itemId) {
        return IntStream.range(0, lineItems.size()).filter(i -> lineItems.get(i).id().equals(itemId)).findFirst()
                .orElseThrow(() -> new RiderLineItemNotFoundException(itemId));
    }

    // ── Enlace público ───────────────────────────────────────────────────────

    @Override
    public String generateShareToken() {
        if (shareToken == null) {
            shareToken = UUID.randomUUID().toString();
            touch();
        }
        return shareToken;
    }

    @Override
    public void revokeShareToken() {
        this.shareToken = null;
        touch();
    }

    private void touch() {
        this.updatedAt = Instant.now();
    }
}
