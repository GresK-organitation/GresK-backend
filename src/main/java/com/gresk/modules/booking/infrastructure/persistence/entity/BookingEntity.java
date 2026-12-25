package com.gresk.modules.booking.infrastructure.persistence.entity;

import com.gresk.modules.booking.domain.model.BookingStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Entity
@Table(name = "bookings")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class BookingEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "promoter_id", updatable = false, nullable = false) private UUID promoterId;
    @Column(name = "artist_id", updatable = false, nullable = false) private UUID artistId;

    @Column(name = "venue_id", updatable = false) private UUID venueId;
    @Column(name = "venue_name", updatable = false, nullable = false) private String venueName;
    @Column(name = "venue_country", updatable = false, nullable = false, length = 100) private String venueCountry;
    @Column(name = "venue_region", updatable = false, length = 100) private String venueRegion;
    @Column(name = "venue_city", updatable = false, nullable = false, length = 100) private String venueCity;
    @Column(name = "venue_radius_km", updatable = false) private Double venueRadiusKm;

    @Column(name = "exclusivity_country", updatable = false, length = 100) private String exclusivityCountry;
    @Column(name = "exclusivity_region", updatable = false, length = 100) private String exclusivityRegion;
    @Column(name = "exclusivity_city", updatable = false, length = 100) private String exclusivityCity;
    @Column(name = "exclusivity_radius_km", updatable = false) private Double exclusivityRadiusKm;
    @Column(name = "exclusivity_days_before", updatable = false) private Integer exclusivityDaysBefore;
    @Column(name = "exclusivity_days_after", updatable = false) private Integer exclusivityDaysAfter;

    @Column(name = "linked_event_id", updatable = false) private UUID linkedEventId;
    @Column(name = "linked_contract_id", updatable = false) private UUID linkedContractId;

    @Column(name = "event_date", nullable = false) private Instant eventDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookingStatus status;

    @Column(name = "hold_expires_at") private Instant holdExpiresAt;
    @Column(name = "day_sheet_show_date") private LocalDate daySheetShowDate;
    @Column(columnDefinition = "TEXT") private String notes;

    // Un hito y una línea solo cambian a través de su reserva: el `version` de aquí los protege también a ellos
    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dueDate, id")
    @BatchSize(size = 100)
    @Builder.Default
    private List<BookingMilestoneEntity> milestones = new ArrayList<>();

    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder")
    @BatchSize(size = 100)
    @Builder.Default
    private List<BookingDaySheetEntryEntity> daySheetEntries = new ArrayList<>();

    @Version
    private Long version;

    @Column(name = "created_at", updatable = false, nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    /** Copia los datos que cambian. Los hitos conservan su fila; la hoja de ruta solo se reescribe si es otra. */
    public void update(BookingEntity changed) {
        eventDate = changed.eventDate;
        status = changed.status;
        holdExpiresAt = changed.holdExpiresAt;
        daySheetShowDate = changed.daySheetShowDate;
        notes = changed.notes;
        updatedAt = changed.updatedAt;
        Map<UUID, BookingMilestoneEntity> byId = changed.milestones.stream()
                .collect(Collectors.toMap(BookingMilestoneEntity::getId, Function.identity()));
        milestones.forEach(milestone -> milestone.update(byId.get(milestone.getId())));
        if (!hasSameDaySheet(changed)) {
            daySheetEntries.clear();
            changed.daySheetEntries.forEach(entry -> daySheetEntries.add(entry.in(this)));
        }
    }

    private boolean hasSameDaySheet(BookingEntity other) {
        if (daySheetEntries.size() != other.daySheetEntries.size()) return false;
        return IntStream.range(0, daySheetEntries.size())
                .allMatch(i -> daySheetEntries.get(i).hasSameContent(other.daySheetEntries.get(i)));
    }
}
