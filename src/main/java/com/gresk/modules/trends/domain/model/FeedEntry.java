package com.gresk.modules.trends.domain.model;

import com.gresk.shared.domain.Secrets;

import java.time.Instant;

/**
 * Una entrada tal como llega en un feed, con los textos ya sin HTML. Puede faltar cualquier dato.
 *
 * @param guid cómo la identifica su medio. Si no lo dice, su enlace; si no cabe, su huella
 */
public record FeedEntry(String guid, String title, String summary, String link, Instant publishedAt) {

    private static final int MAX_GUID_LENGTH = 500;

    public FeedEntry {
        title = title == null ? "" : title.strip();
        summary = summary == null ? "" : summary.strip();
        link = link == null ? "" : link.strip();
        guid = guid == null || guid.isBlank() ? link : guid.strip();
        if (guid.length() > MAX_GUID_LENGTH) guid = Secrets.sha256(guid);
    }

    /** Sin título no hay nada que enseñar, y sin un enlace web no se puede leer. */
    public boolean isPublishable() {
        return !title.isEmpty() && WebUrl.isValid(link);
    }
}
