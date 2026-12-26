package com.gresk.modules.logistics.domain.model.valueobject;

import com.gresk.modules.logistics.domain.exception.InvalidLogisticsDataException;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Set;
import java.util.UUID;

/**
 * Un trayecto.
 *
 * @param arrivalAt         {@code null} si no se sabe
 * @param segmentCode       número de vuelo o de tren
 * @param travelerIds       los miembros del grupo de viaje que van; vacío si no se ha dicho
 */
public record ItinerarySegment(UUID id, SegmentType type, Instant departureAt, String departureLocation, Instant arrivalAt,
                               String arrivalLocation, String carrierOrOperator, String segmentCode, String confirmationReference,
                               String seatOrCapacityInfo, String voucherUrl, String notes, Set<UUID> travelerIds) {

    private static final ZoneId ZONE = ZoneId.of("Europe/Madrid");

    public ItinerarySegment {
        if (id == null) id = UUID.randomUUID();
        Texts.present(type, "Indica el medio de cada trayecto");
        Texts.present(departureAt, "Indica cuándo sale cada trayecto");
        departureLocation = Texts.required(departureLocation, "Indica de dónde sale cada trayecto");
        arrivalLocation = Texts.required(arrivalLocation, "Indica a dónde llega cada trayecto");
        if (arrivalAt != null && arrivalAt.isBefore(departureAt)) {
            throw new InvalidLogisticsDataException("Un trayecto no puede llegar antes de salir");
        }
        carrierOrOperator = Texts.optional(carrierOrOperator);
        segmentCode = Texts.optional(segmentCode);
        confirmationReference = Texts.optional(confirmationReference);
        seatOrCapacityInfo = Texts.optional(seatOrCapacityInfo);
        voucherUrl = Texts.optional(voucherUrl);
        notes = Texts.optional(notes);
        travelerIds = travelerIds == null ? Set.of() : Set.copyOf(travelerIds);
    }

    /** Si ese día, en hora de Madrid, se está viajando. */
    public boolean isOn(LocalDate day) {
        LocalDate first = localDeparture().toLocalDate();
        LocalDate last = arrivalAt == null ? first : localArrival().toLocalDate();
        return !day.isBefore(first) && !day.isAfter(last);
    }

    /** Cuándo sale, en hora de Madrid. */
    public LocalDateTime localDeparture() {
        return LocalDateTime.ofInstant(departureAt, ZONE);
    }

    /** Cuándo llega, en hora de Madrid; {@code null} si no se sabe. */
    public LocalDateTime localArrival() {
        return arrivalAt == null ? null : LocalDateTime.ofInstant(arrivalAt, ZONE);
    }
}
