package com.gresk.modules.artist.domain.model.profile;

import com.gresk.modules.artist.domain.exception.profile.InvalidSocialUrlException;

import java.net.URI;
import java.net.URISyntaxException;

/** Enlaces públicos de un artista; vacíos si no tiene. */
public record SocialLinks(String instagramUrl, String spotifyUrl) {

    public SocialLinks {
        instagramUrl = validated(instagramUrl, "Instagram");
        spotifyUrl = validated(spotifyUrl, "Spotify");
    }

    public static SocialLinks of(String instagram, String spotify) {
        return new SocialLinks(instagram, spotify);
    }

    private static String validated(String url, String platform) {
        if (url == null || url.isBlank()) return "";
        URI uri = parse(url.trim(), platform);
        if (!"http".equalsIgnoreCase(uri.getScheme()) && !"https".equalsIgnoreCase(uri.getScheme())) {
            throw new InvalidSocialUrlException("El enlace de " + platform + " tiene que empezar por http o https");
        }
        if (uri.getHost() == null) throw new InvalidSocialUrlException("El enlace de " + platform + " no está completo");
        return uri.toString();
    }

    private static URI parse(String url, String platform) {
        try {
            return new URI(url);
        } catch (URISyntaxException e) {
            throw new InvalidSocialUrlException("El enlace de " + platform + " no es válido");
        }
    }
}
