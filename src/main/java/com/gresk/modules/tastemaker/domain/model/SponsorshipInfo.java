package com.gresk.modules.tastemaker.domain.model;

import com.gresk.modules.tastemaker.domain.exception.InvalidRecommendationException;

/** Si alguien paga por la recomendación, y quién. Lo declara el propio creador. */
public record SponsorshipInfo(boolean sponsored, String sponsorName) {

    public static final SponsorshipInfo ORGANIC = new SponsorshipInfo(false, null);

    private static final int MAX_NAME_LENGTH = 150;

    public SponsorshipInfo {
        if (sponsorName != null && sponsorName.isBlank()) sponsorName = null;
        if (sponsored && sponsorName == null) {
            throw new InvalidRecommendationException("Una recomendación patrocinada tiene que decir quién la patrocina");
        }
        if (!sponsored && sponsorName != null) {
            throw new InvalidRecommendationException("Solo una recomendación patrocinada puede llevar patrocinador");
        }
        if (sponsored && sponsorName.length() > MAX_NAME_LENGTH) {
            throw new InvalidRecommendationException("El patrocinador no puede superar " + MAX_NAME_LENGTH + " caracteres");
        }
    }
}
