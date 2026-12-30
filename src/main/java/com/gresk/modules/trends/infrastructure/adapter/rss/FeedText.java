package com.gresk.modules.trends.infrastructure.adapter.rss;

import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;

/** Convierte el HTML de un feed en texto plano con una lista blanca: fuera de ella no pasa ninguna etiqueta, ni el código de un script. */
final class FeedText {

    /** Solo para no pegar las palabras de dos párrafos; después también se quitan. */
    private static final Safelist BLOCKS = new Safelist().addTags("p", "br", "div", "li", "blockquote", "h1", "h2", "h3", "h4", "h5", "h6");

    private FeedText() {}

    /** @param html {@code null} se trata como vacío */
    static String plain(String html) {
        return html == null ? "" : Jsoup.parseBodyFragment(Jsoup.clean(html, BLOCKS)).text().strip();
    }
}
