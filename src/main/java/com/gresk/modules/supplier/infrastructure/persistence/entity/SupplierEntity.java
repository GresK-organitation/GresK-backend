package com.gresk.modules.supplier.infrastructure.persistence.entity;

import com.gresk.modules.supplier.api.SupplierCategory;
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

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "suppliers")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class SupplierEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "promoter_id", updatable = false, nullable = false) private UUID promoterId;
    @Column(nullable = false) private String name;
    @Column(name = "contact_name", length = 150) private String contactName;
    @Column(name = "contact_email", length = 150) private String contactEmail;
    @Column(name = "contact_phone", length = 50) private String contactPhone;
    @Column(name = "service_city", length = 150) private String serviceCity;
    @Column(nullable = false) private boolean active;

    @ElementCollection
    @CollectionTable(name = "supplier_specialties", joinColumns = @JoinColumn(name = "supplier_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "category", length = 20)
    @BatchSize(size = 100)
    @Builder.Default
    private Set<SupplierCategory> specialties = new HashSet<>();

    @OneToMany(mappedBy = "supplier", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position, id")
    @BatchSize(size = 100)
    @Builder.Default
    private List<CatalogItemEntity> catalog = new ArrayList<>();

    @Version
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt;

    public void update(SupplierEntity changed) {
        active = changed.active;
        ChildRows.replace(catalog, changed.catalog, CatalogItemEntity::getId, (saved, same) -> { }, item -> item.adoptedBy(this));
    }
}
