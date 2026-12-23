package com.gresk.modules.artist.infrastructure.persistence.entity.roster;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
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
@Table(name = "band_member")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class BandMemberEntity {

    @Id
    private UUID id;

    @Column(name = "artist_id", nullable = false, updatable = false)
    private UUID artistId;

    @Column(name = "promoter_id", nullable = false, updatable = false)
    private UUID promoterId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "role_in_band", length = 100)
    private String roleInBand;

    @ElementCollection
    @BatchSize(size = 100)
    @CollectionTable(name = "band_member_document", joinColumns = @JoinColumn(name = "band_member_id"))
    @Builder.Default
    private List<IdentityDocumentEmbeddable> documents = new ArrayList<>();

    @Column(nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(nullable = false)
    private Long version;

    public void update(BandMemberEntity changed) {
        updatedAt = changed.updatedAt;
        if (!documents.equals(changed.documents)) {
            documents.clear();
            documents.addAll(changed.documents);
        }
    }
}
