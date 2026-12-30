package com.gresk.modules.trends.domain.model;

import com.gresk.modules.trends.domain.exception.InvalidChronicleTransitionException;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

/** Un artículo de un medio aprobado: título, extracto y enlace. Se lee en el medio, nunca aquí. */
@Getter
public final class Chronicle {

    private static final int MAX_TITLE_LENGTH = 500;

    private final ChronicleId id;
    private final FeedSourceId feedSourceId;
    private final String guid;
    private final String title;
    private final ChronicleExcerpt excerpt;
    private final String link;
    private final SourceAttribution source;
    private final Instant originalPublishedAt;
    private final Instant ingestedAt;
    private ChronicleStatus status;

    @Builder(builderMethodName = "reconstitute", builderClassName = "Reconstitution")
    private Chronicle(ChronicleId id, FeedSourceId feedSourceId, String guid, String title, ChronicleExcerpt excerpt, String link,
                      SourceAttribution source, Instant originalPublishedAt, Instant ingestedAt, ChronicleStatus status) {
        this.id = id;
        this.feedSourceId = feedSourceId;
        this.guid = guid;
        this.title = title;
        this.excerpt = excerpt;
        this.link = link;
        this.source = source;
        this.originalPublishedAt = originalPublishedAt;
        this.ingestedAt = ingestedAt;
        this.status = status;
    }

    /**
     * Se publica sola: el medio ya está aprobado. Sin resumen, el extracto es el título. Una fecha que falta o está en el futuro
     * pasa a ser la de ahora, para que no se quede arriba del todo.
     *
     * @param entry que se pueda publicar ({@link FeedEntry#isPublishable()})
     */
    public static Chronicle publish(FeedEntry entry, FeedSource source, Instant now) {
        if (!entry.isPublishable()) throw new IllegalArgumentException("The entry has no title or no web link");
        String title = ShortText.truncate(entry.title(), MAX_TITLE_LENGTH);
        Instant published = entry.publishedAt() == null || entry.publishedAt().isAfter(now) ? now : entry.publishedAt();
        return new Chronicle(ChronicleId.generate(), source.getId(), entry.guid(), title,
                ChronicleExcerpt.truncate(entry.summary().isEmpty() ? title : entry.summary()), entry.link(), source.attribution(),
                published, now, ChronicleStatus.PUBLISHED);
    }

    public void hide() {
        if (status != ChronicleStatus.PUBLISHED) throw new InvalidChronicleTransitionException("Esta crónica ya está oculta.");
        status = ChronicleStatus.HIDDEN;
    }
}
