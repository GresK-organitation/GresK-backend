package com.gresk.modules.curation.infrastructure.persistence.entity;

import com.gresk.modules.curation.domain.model.ListVisibility;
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
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "curated_lists")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CuratedListEntity {

    @Id
    private UUID id;

    @Column(name = "owner_id", nullable = false, updatable = false)
    private UUID ownerId;

    @Column(length = 120, nullable = false)
    private String title;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(length = 10, nullable = false)
    private ListVisibility visibility;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private Long version;

    @OneToMany(mappedBy = "list", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position")
    @BatchSize(size = 100)
    @Builder.Default
    private List<CuratedListItemEntity> items = new ArrayList<>();

    /** Copia los cambios: añade los elementos nuevos, quita los que ya no están y mueve los demás. */
    public void update(CuratedListEntity changed) {
        title = changed.title;
        description = changed.description;
        visibility = changed.visibility;
        updatedAt = changed.updatedAt;

        Map<UUID, CuratedListItemEntity> wanted = new LinkedHashMap<>();
        changed.items.forEach(item -> wanted.put(item.getId(), item));
        items.removeIf(item -> !wanted.containsKey(item.getId()));
        items.forEach(item -> item.moveTo(wanted.remove(item.getId()).getPosition()));
        wanted.values().forEach(this::addItem);
    }

    public void addItem(CuratedListItemEntity item) {
        item.attachTo(this);
        items.add(item);
    }
}
