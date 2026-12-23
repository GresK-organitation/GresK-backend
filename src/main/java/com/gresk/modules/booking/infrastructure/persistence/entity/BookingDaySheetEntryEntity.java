package com.gresk.modules.booking.infrastructure.persistence.entity;

import com.gresk.modules.booking.domain.model.valueobject.DaySheetItemType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalTime;
import java.util.Objects;
import java.util.UUID;

/** No se edita: si la hoja de ruta cambia, sus líneas se escriben de nuevo. */
@Entity
@Immutable
@Table(name = "booking_day_sheet_entries")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class BookingDaySheetEntryEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", updatable = false, nullable = false)
    private BookingEntity booking;

    // Hora del reloj del recinto: sin este tipo, hibernate.jdbc.time_zone=UTC la desplazaría
    @JdbcTypeCode(SqlTypes.LOCAL_TIME)
    @Column(name = "entry_time", nullable = false)
    private LocalTime entryTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DaySheetItemType type;

    @Column(nullable = false) private String label;
    @Column(columnDefinition = "TEXT") private String notes;
    @Column(name = "sort_order", nullable = false) private int sortOrder;

    /** Esta línea, en otra instancia de la misma reserva. */
    BookingDaySheetEntryEntity in(BookingEntity owner) {
        return new BookingDaySheetEntryEntity(id, owner, entryTime, type, label, notes, sortOrder);
    }

    boolean hasSameContent(BookingDaySheetEntryEntity other) {
        return entryTime.equals(other.entryTime) && type == other.type && label.equals(other.label) && Objects.equals(notes, other.notes);
    }
}
