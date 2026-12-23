package com.gresk.modules.rider.infrastructure.persistence.entity;

import com.gresk.modules.rider.domain.model.RiderStatus;
import com.gresk.modules.rider.domain.model.valueobject.StageElement;
import com.gresk.shared.infrastructure.persistence.ChildRows;
import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "technical_riders")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class RiderEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "artist_id", updatable = false, nullable = false) private UUID artistId;
    @Column(name = "promoter_id", updatable = false, nullable = false) private UUID promoterId;
    @Column(nullable = false) private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RiderStatus status;

    @Column(nullable = false) private boolean archived;
    @Column(name = "share_token", length = 36, unique = true) private String shareToken;

    @Column(name = "sound_check_duration_minutes") private Integer soundCheckDurationMinutes;
    @Column(name = "sound_check_notes", columnDefinition = "TEXT") private String soundCheckNotes;

    @Column(name = "stage_width_meters", precision = 6, scale = 2) private BigDecimal stageWidthMeters;
    @Column(name = "stage_depth_meters", precision = 6, scale = 2) private BigDecimal stageDepthMeters;
    @Column(name = "stage_min_height_meters", precision = 6, scale = 2) private BigDecimal stageMinHeightMeters;
    @Column(name = "power_outlets") private Integer powerOutlets;
    @Column(name = "has_drum_riser", nullable = false) private boolean hasDrumRiser;

    /** {@code null} si no hay plano. */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "stage_elements", columnDefinition = "jsonb")
    private List<StageElement> stageElements;

    @Column(name = "additional_notes", columnDefinition = "TEXT") private String additionalNotes;
    @Column(name = "hospitality_notes", columnDefinition = "TEXT") private String hospitalityNotes;

    @ElementCollection
    @CollectionTable(name = "rider_staff", joinColumns = @JoinColumn(name = "rider_id"))
    @OrderBy("position")
    @BatchSize(size = 100)
    @Builder.Default
    private List<StaffMemberEmbeddable> staff = new ArrayList<>();

    // Un ítem solo cambia a través de su rider: el `version` de aquí lo protege también a él
    @OneToMany(mappedBy = "rider", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position")
    @BatchSize(size = 100)
    @Builder.Default
    private List<RiderLineItemEntity> lineItems = new ArrayList<>();

    @Version
    private Long version;

    @Column(name = "created_at", updatable = false, nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    public void update(RiderEntity changed) {
        name = changed.name;
        status = changed.status;
        archived = changed.archived;
        shareToken = changed.shareToken;
        soundCheckDurationMinutes = changed.soundCheckDurationMinutes;
        soundCheckNotes = changed.soundCheckNotes;
        stageWidthMeters = changed.stageWidthMeters;
        stageDepthMeters = changed.stageDepthMeters;
        stageMinHeightMeters = changed.stageMinHeightMeters;
        powerOutlets = changed.powerOutlets;
        hasDrumRiser = changed.hasDrumRiser;
        stageElements = changed.stageElements;
        additionalNotes = changed.additionalNotes;
        hospitalityNotes = changed.hospitalityNotes;
        updatedAt = changed.updatedAt;
        if (!List.copyOf(staff).equals(changed.staff)) {
            staff.clear();
            staff.addAll(changed.staff);
        }
        ChildRows.replace(lineItems, changed.lineItems, RiderLineItemEntity::getId, RiderLineItemEntity::update, item -> item.in(this));
    }
}
