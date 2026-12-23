package com.gresk.modules.show.domain.model;

import com.gresk.modules.show.domain.exception.IncompleteShowException;
import com.gresk.modules.show.domain.exception.InvalidShowDataException;
import com.gresk.modules.show.domain.exception.InvalidShowStatusTransitionException;
import com.gresk.modules.show.domain.exception.ShowAlreadySettledException;
import com.gresk.modules.show.domain.exception.VenueCapacityExceededException;
import com.gresk.modules.show.domain.exception.VenueHoldExpiredException;
import com.gresk.modules.show.domain.model.valueobject.FinancialSimulation;
import com.gresk.modules.show.domain.model.valueobject.FinancialViabilityReport;
import com.gresk.modules.show.domain.model.valueobject.HoldWindow;
import com.gresk.modules.show.domain.model.valueobject.SettlementSummary;
import com.gresk.modules.show.domain.model.valueobject.VenueBooking;
import com.gresk.shared.domain.id.PromoterId;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

/**
 * La producción de un concierto: el expediente interno de la promotora, de la idea a la liquidación. No es el {@code Event} que ve el
 * público: ese lo crea su ficha de venta y se publica al abrir la venta.
 *
 * <p>La bitácora ({@link ShowLogEntry}) va aparte para no cargar todo el histórico con cada cambio.
 */
@Getter
public final class Show {

    private final ShowId id;
    private final PromoterId promoterId;
    private final Instant createdAt;
    private String name;
    private Instant scheduledDate;
    private VenueBooking venueBooking;
    private HoldWindow holdWindow;
    private FinancialSimulation financialSimulation;
    private ShowStatus status;
    private SettlementSummary settlement;
    private UUID linkedMarketplaceEventId;
    private String cancellationReason;
    private Instant updatedAt;

    private Show(ShowId id, PromoterId promoterId, Instant createdAt, String name, Instant scheduledDate, VenueBooking venueBooking,
                 HoldWindow holdWindow, FinancialSimulation financialSimulation, ShowStatus status, SettlementSummary settlement,
                 UUID linkedMarketplaceEventId, String cancellationReason, Instant updatedAt) {
        this.id = id;
        this.promoterId = promoterId;
        this.createdAt = createdAt;
        this.name = name;
        this.scheduledDate = scheduledDate;
        this.venueBooking = venueBooking;
        this.holdWindow = holdWindow;
        this.financialSimulation = financialSimulation;
        this.status = status;
        this.settlement = settlement;
        this.linkedMarketplaceEventId = linkedMarketplaceEventId;
        this.cancellationReason = cancellationReason;
        this.updatedAt = updatedAt;
    }

    /** @param tentativeDate {@code null} si aún no se sabe */
    public static Show create(PromoterId promoterId, String name, Instant tentativeDate) {
        Instant now = Instant.now();
        return new Show(ShowId.generate(), promoterId, now, requireName(name), tentativeDate,
                null, null, null, ShowStatus.BORRADOR, null, null, null, now);
    }

    public static Show reconstitute(ShowId id, PromoterId promoterId, Instant createdAt, String name, Instant scheduledDate,
                                    VenueBooking venueBooking, HoldWindow holdWindow, FinancialSimulation financialSimulation,
                                    ShowStatus status, SettlementSummary settlement, UUID linkedMarketplaceEventId,
                                    String cancellationReason, Instant updatedAt) {
        return new Show(id, promoterId, createdAt, name, scheduledDate, venueBooking, holdWindow, financialSimulation, status,
                settlement, linkedMarketplaceEventId, cancellationReason, updatedAt);
    }

    // ── Edición: solo en borrador o con una opción ───────────────────────────

    public void updateDetails(String name, Instant scheduledDate) {
        requireEditable();
        this.name = requireName(name);
        this.scheduledDate = scheduledDate;
        touch();
    }

    public void selectVenue(VenueBooking venueBooking) {
        requireEditable();
        this.venueBooking = venueBooking;
        touch();
    }

    /** Guarda los costes e ingresos previstos y calcula cuántas entradas hacen falta para cubrirlos. */
    public FinancialViabilityReport simulate(FinancialSimulation simulation) {
        requireEditable();
        if (venueBooking == null) throw new IncompleteShowException("Elige un recinto y su aforo antes de simular la viabilidad");
        this.financialSimulation = simulation;
        touch();
        return simulation.calculateBreakEven(venueBooking.confirmedCapacity());
    }

    /**
     * Comprueba que se puede cambiar la ficha de venta con ese aforo.
     *
     * @param totalCapacity entradas a la venta; {@code null} si no se indica
     */
    public void requireListingAllowed(Integer totalCapacity) {
        if (!status.allowsListingDraftEdits()) throw new InvalidShowStatusTransitionException(status, status);
        if (venueBooking != null && totalCapacity != null && totalCapacity > venueBooking.confirmedCapacity()) {
            throw new VenueCapacityExceededException(totalCapacity, venueBooking.confirmedCapacity());
        }
    }

    /** Enlaza el evento que hace de ficha de venta. Sigue siendo un borrador hasta {@link #openSales()}. */
    public void attachListing(UUID eventId) {
        requireListingAllowed(null);
        this.linkedMarketplaceEventId = eventId;
        touch();
    }

    // ── Estados ──────────────────────────────────────────────────────────────

    public void placeHold(HoldWindow holdWindow) {
        requireTransition(ShowStatus.OPCION_HOLD);
        if (venueBooking == null) throw new IncompleteShowException("Elige un recinto y su aforo antes de pedir una opción");
        this.holdWindow = holdWindow;
        moveTo(ShowStatus.OPCION_HOLD);
    }

    public boolean hasExpiredHold(Instant now) {
        return status == ShowStatus.OPCION_HOLD && holdWindow != null && holdWindow.isExpired(now);
    }

    /** Vuelve a borrador y pierde el recinto, que ya no está reservado. */
    public void expireHold() {
        requireTransition(ShowStatus.BORRADOR);
        this.venueBooking = null;
        this.holdWindow = null;
        moveTo(ShowStatus.BORRADOR);
    }

    public void confirm() {
        requireTransition(ShowStatus.CONFIRMADO);
        if (scheduledDate == null) throw new IncompleteShowException("Para confirmar la producción falta la fecha");
        if (venueBooking == null) throw new IncompleteShowException("Para confirmar la producción falta el recinto con su aforo");
        if (hasExpiredHold(Instant.now())) throw new VenueHoldExpiredException(id);
        this.holdWindow = null;
        moveTo(ShowStatus.CONFIRMADO);
    }

    public void openSales() {
        requireTransition(ShowStatus.EN_VENTA);
        if (venueBooking == null || financialSimulation == null) {
            throw new IncompleteShowException("Para abrir la venta falta el recinto con su aforo o la simulación de viabilidad");
        }
        if (linkedMarketplaceEventId == null) {
            throw new IncompleteShowException("Para abrir la venta, completa antes la ficha pública (precio, aforo y ubicación)");
        }
        moveTo(ShowStatus.EN_VENTA);
    }

    public void startExecution() {
        requireTransition(ShowStatus.EN_EJECUCION);
        moveTo(ShowStatus.EN_EJECUCION);
    }

    public void finish() {
        requireTransition(ShowStatus.FINALIZADO);
        moveTo(ShowStatus.FINALIZADO);
    }

    public void settle(SettlementSummary settlement) {
        if (status == ShowStatus.LIQUIDADO) throw new ShowAlreadySettledException(id);
        requireTransition(ShowStatus.LIQUIDADO);
        this.settlement = settlement;
        moveTo(ShowStatus.LIQUIDADO);
    }

    /** @param reason {@code null} si no se indica */
    public void cancel(String reason) {
        requireTransition(ShowStatus.CANCELADO);
        this.cancellationReason = reason;
        moveTo(ShowStatus.CANCELADO);
    }

    private static String requireName(String name) {
        if (name == null || name.isBlank()) throw new InvalidShowDataException("La producción necesita un nombre.");
        return name;
    }

    private void requireEditable() {
        if (!status.isEditable()) throw new InvalidShowStatusTransitionException(status, status);
    }

    private void requireTransition(ShowStatus target) {
        if (!status.canTransitionTo(target)) throw new InvalidShowStatusTransitionException(status, target);
    }

    private void moveTo(ShowStatus target) {
        this.status = target;
        touch();
    }

    private void touch() {
        this.updatedAt = Instant.now();
    }
}
