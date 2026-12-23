package com.gresk.modules.journal.infrastructure.persistence.entity;

import com.gresk.modules.journal.domain.model.DatePrecision;
import com.gresk.modules.journal.domain.model.JournalEntrySource;
import com.gresk.modules.journal.domain.model.JournalVisibility;
import com.gresk.modules.journal.domain.model.RatingCriterion;
import com.gresk.shared.domain.MusicGenre;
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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Entity
@Table(name = "journal_entries")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class JournalEntryEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Column(name = "artist_name", length = 150)
    private String artistName;

    @Column(name = "artist_id")
    private UUID artistId;

    @Column(name = "approx_date", nullable = false)
    private LocalDate approxDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "date_precision", length = 10, nullable = false)
    private DatePrecision datePrecision;

    @Column(name = "venue_name", length = 150)
    private String venueName;

    @Column(length = 100)
    private String city;

    @Column(name = "event_id")
    private UUID eventId;

    @Column(length = 1000)
    private String notes;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "rating_criteria", columnDefinition = "jsonb", nullable = false)
    private List<RatingCriterion> criteria;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private MusicGenre genre;

    @Enumerated(EnumType.STRING)
    @Column(length = 10, nullable = false)
    private JournalVisibility visibility;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false, updatable = false)
    private JournalEntrySource source;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private Long version;

    @OneToMany(mappedBy = "entry", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("displayOrder, createdAt")
    @BatchSize(size = 100)
    @Builder.Default
    private List<JournalEntryMediaEntity> media = new ArrayList<>();

    /** Copia los cambios. De las fotos y los vídeos, solo añade los nuevos y quita los que ya no están. */
    public void update(JournalEntryEntity changed) {
        artistName = changed.artistName;
        artistId = changed.artistId;
        approxDate = changed.approxDate;
        datePrecision = changed.datePrecision;
        venueName = changed.venueName;
        city = changed.city;
        eventId = changed.eventId;
        notes = changed.notes;
        criteria = changed.criteria;
        genre = changed.genre;
        visibility = changed.visibility;
        updatedAt = changed.updatedAt;

        Set<UUID> kept = changed.media.stream().map(JournalEntryMediaEntity::getId).collect(Collectors.toSet());
        media.removeIf(item -> !kept.contains(item.getId()));
        Set<UUID> current = media.stream().map(JournalEntryMediaEntity::getId).collect(Collectors.toSet());
        changed.media.stream().filter(item -> !current.contains(item.getId())).forEach(this::addMedia);
    }

    public void addMedia(JournalEntryMediaEntity item) {
        item.attachTo(this);
        media.add(item);
    }
}
