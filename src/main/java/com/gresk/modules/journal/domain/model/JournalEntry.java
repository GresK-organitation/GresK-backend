package com.gresk.modules.journal.domain.model;

import com.gresk.modules.journal.domain.exception.TooManyMediaItemsException;
import com.gresk.shared.domain.id.JournalEntryId;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.valueobject.AssetId;
import lombok.Getter;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Una entrada del diario musical: cualquier concierto que alguien quiera recordar, con o sin entrada comprada. No es una reseña:
 * nunca cuenta en las medias de los eventos ni de los artistas.
 */
@Getter
public final class JournalEntry {

    private static final int MAX_PHOTOS = 10;
    private static final int MAX_VIDEOS = 5;

    private final JournalEntryId id;
    private final UserId userId;
    private final JournalEntrySource source;
    private final Instant createdAt;
    private JournalEntryContent content;
    /** En el orden en que se enseñan. */
    private List<JournalMedia> media;
    private Instant updatedAt;

    public JournalEntry(JournalEntryId id, UserId userId, JournalEntrySource source, JournalEntryContent content, List<JournalMedia> media,
                        Instant createdAt, Instant updatedAt) {
        this.id = Objects.requireNonNull(id);
        this.userId = Objects.requireNonNull(userId);
        this.source = Objects.requireNonNull(source);
        this.content = Objects.requireNonNull(content);
        this.media = List.copyOf(media);
        this.createdAt = Objects.requireNonNull(createdAt);
        this.updatedAt = Objects.requireNonNull(updatedAt);
    }

    public static JournalEntry create(UserId userId, JournalEntrySource source, JournalEntryContent content) {
        Instant now = Instant.now();
        return new JournalEntry(JournalEntryId.generate(), userId, source, content, List.of(), now, now);
    }

    public void update(JournalEntryContent newContent) {
        content = Objects.requireNonNull(newContent);
        updatedAt = Instant.now();
    }

    public void addPhoto(AssetId photo) {
        add(new JournalMedia(JournalMediaId.generate(), JournalMediaType.PHOTO, photo, nextPosition(), null));
    }

    public void addVideo(AssetId video, int durationSeconds) {
        add(new JournalMedia(JournalMediaId.generate(), JournalMediaType.VIDEO, video, nextPosition(), durationSeconds));
    }

    /** @throws TooManyMediaItemsException si ya no cabe otra foto (10) u otro vídeo (5) */
    public void requireRoomFor(JournalMediaType type) {
        long current = media.stream().filter(item -> item.mediaType() == type).count();
        if (type == JournalMediaType.PHOTO && current >= MAX_PHOTOS) {
            throw new TooManyMediaItemsException("Cada entrada admite hasta " + MAX_PHOTOS + " fotos.");
        }
        if (type == JournalMediaType.VIDEO && current >= MAX_VIDEOS) {
            throw new TooManyMediaItemsException("Cada entrada admite hasta " + MAX_VIDEOS + " vídeos.");
        }
    }

    /** @return lo que se ha quitado, o vacío si no estaba */
    public Optional<JournalMedia> removeMedia(JournalMediaId mediaId) {
        Optional<JournalMedia> removed = media.stream().filter(item -> item.id().equals(mediaId)).findFirst();
        removed.ifPresent(item -> {
            media = media.stream().filter(other -> !other.equals(item)).toList();
            updatedAt = Instant.now();
        });
        return removed;
    }

    public boolean belongsTo(UserId user) {
        return userId.equals(user);
    }

    public boolean isPublic() {
        return content.visibility() == JournalVisibility.PUBLIC;
    }

    private void add(JournalMedia item) {
        requireRoomFor(item.mediaType());
        media = Stream.concat(media.stream(), Stream.of(item)).toList();
        updatedAt = Instant.now();
    }

    private int nextPosition() {
        return media.stream().mapToInt(JournalMedia::displayOrder).max().orElse(-1) + 1;
    }
}
