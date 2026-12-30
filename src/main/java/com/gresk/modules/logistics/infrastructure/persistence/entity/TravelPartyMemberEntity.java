package com.gresk.modules.logistics.infrastructure.persistence.entity;

import com.gresk.modules.logistics.domain.model.valueobject.PersonType;
import com.gresk.modules.logistics.domain.model.valueobject.RoomType;
import com.gresk.modules.logistics.domain.model.valueobject.TravelRole;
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
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "travel_party_members")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class TravelPartyMemberEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "travel_party_id", updatable = false, nullable = false)
    private TravelPartyEntity travelParty;

    @Column(nullable = false) private int position;

    @Enumerated(EnumType.STRING)
    @Column(name = "person_type", nullable = false, length = 20)
    private PersonType personType;

    @Column(name = "person_id", nullable = false) private UUID personId;
    @Column(name = "display_name", nullable = false) private String displayName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TravelRole role;

    @Column(nullable = false) private boolean active;

    @Enumerated(EnumType.STRING)
    @Column(name = "preferred_room_type", length = 20)
    private RoomType preferredRoomType;

    @Column(name = "preferred_roommate_id") private UUID preferredRoommateId;

    @ElementCollection
    @CollectionTable(name = "travel_party_member_do_not_share", joinColumns = @JoinColumn(name = "member_id"))
    @Column(name = "other_member_id", nullable = false)
    @BatchSize(size = 100)
    @Builder.Default
    private Set<UUID> doNotShareWith = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "travel_party_member_needs", joinColumns = @JoinColumn(name = "member_id"))
    @OrderBy("position")
    @BatchSize(size = 100)
    @Builder.Default
    private List<IndividualNeedEmbeddable> needs = new ArrayList<>();

    void update(TravelPartyMemberEntity changed) {
        position = changed.position;
        personType = changed.personType;
        personId = changed.personId;
        displayName = changed.displayName;
        role = changed.role;
        active = changed.active;
        preferredRoomType = changed.preferredRoomType;
        preferredRoommateId = changed.preferredRoommateId;
        ChildRows.replaceValues(doNotShareWith, changed.doNotShareWith);
        ChildRows.replaceValues(needs, changed.needs);
    }

    TravelPartyMemberEntity in(TravelPartyEntity parent) {
        travelParty = parent;
        return this;
    }
}
