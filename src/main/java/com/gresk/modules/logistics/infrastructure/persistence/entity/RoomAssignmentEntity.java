package com.gresk.modules.logistics.infrastructure.persistence.entity;

import com.gresk.modules.logistics.domain.model.valueobject.RoomType;
import com.gresk.shared.infrastructure.persistence.ChildRows;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "room_assignments")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class RoomAssignmentEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rooming_list_id", updatable = false, nullable = false)
    private RoomingListEntity roomingList;

    @Column(nullable = false) private int position;

    @Enumerated(EnumType.STRING)
    @Column(name = "room_type", nullable = false, length = 20)
    private RoomType roomType;

    @Column(name = "room_number", length = 20) private String roomNumber;

    @ElementCollection
    @CollectionTable(name = "room_assignment_occupants", joinColumns = @JoinColumn(name = "assignment_id"))
    @OrderColumn(name = "occupant_order")
    @Column(name = "occupant_id", nullable = false)
    @BatchSize(size = 100)
    @Builder.Default
    private List<UUID> occupantIds = new ArrayList<>();

    void update(RoomAssignmentEntity changed) {
        position = changed.position;
        roomType = changed.roomType;
        roomNumber = changed.roomNumber;
        ChildRows.replaceValues(occupantIds, changed.occupantIds);
    }

    RoomAssignmentEntity in(RoomingListEntity parent) {
        roomingList = parent;
        return this;
    }
}
