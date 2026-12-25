package com.gresk.modules.logistics.infrastructure.persistence.entity;

import com.gresk.shared.infrastructure.persistence.ChildRows;
import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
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
import java.util.UUID;

@Entity
@Table(name = "rooming_lists")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class RoomingListEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "tour_id", updatable = false, nullable = false) private UUID tourId;
    @Column(name = "promoter_id", updatable = false, nullable = false) private UUID promoterId;
    @Column(name = "hotel_name", nullable = false) private String hotelName;
    @Column(name = "hotel_address") private String hotelAddress;
    @Column(name = "check_in_date", nullable = false) private LocalDate checkInDate;
    @Column(name = "check_out_date", nullable = false) private LocalDate checkOutDate;

    @ElementCollection
    @CollectionTable(name = "rooming_list_allotments", joinColumns = @JoinColumn(name = "rooming_list_id"))
    @OrderBy("position")
    @BatchSize(size = 100)
    @Builder.Default
    private List<RoomAllotmentEmbeddable> allotments = new ArrayList<>();

    // Una habitación solo cambia a través de su reparto: el `version` de aquí la protege también a ella
    @OneToMany(mappedBy = "roomingList", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position")
    @BatchSize(size = 100)
    @Builder.Default
    private List<RoomAssignmentEntity> assignments = new ArrayList<>();

    @Version
    private Long version;

    @Column(name = "created_at", updatable = false, nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    public void update(RoomingListEntity changed) {
        hotelName = changed.hotelName;
        hotelAddress = changed.hotelAddress;
        checkInDate = changed.checkInDate;
        checkOutDate = changed.checkOutDate;
        updatedAt = changed.updatedAt;
        ChildRows.replaceValues(allotments, changed.allotments);
        ChildRows.replace(assignments, changed.assignments, RoomAssignmentEntity::getId, RoomAssignmentEntity::update, room -> room.in(this));
    }
}
