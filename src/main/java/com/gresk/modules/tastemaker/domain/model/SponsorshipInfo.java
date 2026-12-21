package com.gresk.modules.tastemaker.domain.model;

import com.gresk.modules.tastemaker.domain.exception.InvalidRecommendationException;

/**
 * Disclosure de patrocinio — existe desde el día uno aunque en v1 no haya
 * comisión ni dinero moviéndose. Es la única señal fiable de conflicto de
 * interés para los casos que el cálculo automático no puede cubrir (sello
 * recomendando su propio catálogo, venue sin ownership en el dominio):
 * ver PublishRecommendationUseCase.
 */
public record SponsorshipInfo(boolean sponsored, String sponsorName) {

    public static final SponsorshipInfo ORGANIC = new SponsorshipInfo(false, null);

    public SponsorshipInfo {
        if (sponsored && (sponsorName == null || sponsorName.isBlank())) {
            throw new InvalidRecommendationException("Una recomendación patrocinada tiene que decir quién la patrocina");
        }
        if (!sponsored && sponsorName != null && !sponsorName.isBlank()) {
            throw new InvalidRecommendationException("Solo una recomendación patrocinada puede llevar patrocinador");
        }
    }
}
