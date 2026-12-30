package com.gresk.modules.trends.domain.model;

import java.net.URI;
import java.net.URISyntaxException;

/** Las direcciones que se guardan y se enlazan: solo páginas web. Deja fuera, por ejemplo, {@code javascript:} y {@code file:}. */
final class WebUrl {

    private static final int MAX_LENGTH = 2048;

    private WebUrl() {}

    static boolean isValid(String url) {
        if (url == null || url.length() > MAX_LENGTH) return false;
        try {
            URI uri = new URI(url);
            return ("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme()))
                    && uri.getHost() != null && uri.getUserInfo() == null;
        } catch (URISyntaxException e) {
            return false;
        }
    }
}
