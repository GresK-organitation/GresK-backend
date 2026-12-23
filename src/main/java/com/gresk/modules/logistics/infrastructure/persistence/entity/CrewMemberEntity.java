package com.gresk.modules.logistics.infrastructure.persistence.entity;

import com.gresk.shared.infrastructure.persistence.ChildRows;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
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
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "crew_members")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CrewMemberEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "promoter_id", updatable = false, nullable = false) private UUID promoterId;
    @Column(nullable = false, length = 100) private String name;
    @Column(name = "default_role", nullable = false, length = 100) private String defaultRole;
    @Column(name = "contact_phone", length = 50) private String contactPhone;
    @Column(name = "contact_email") private String contactEmail;
    @Column(nullable = false) private boolean active;

    @ElementCollection
    @CollectionTable(name = "crew_member_document", joinColumns = @JoinColumn(name = "crew_member_id"))
    @OrderBy("type")
    @BatchSize(size = 100)
    @Builder.Default
    private List<CrewMemberDocumentEmbeddable> documents = new ArrayList<>();

    @Version
    private Long version;

    @Column(name = "created_at", updatable = false, nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    public void update(CrewMemberEntity changed) {
        name = changed.name;
        defaultRole = changed.defaultRole;
        contactPhone = changed.contactPhone;
        contactEmail = changed.contactEmail;
        active = changed.active;
        updatedAt = changed.updatedAt;
        ChildRows.replaceValues(documents, changed.documents);
    }
}
