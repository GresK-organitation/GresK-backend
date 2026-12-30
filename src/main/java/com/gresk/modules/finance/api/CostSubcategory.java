package com.gresk.modules.finance.api;

/** En qué se gasta el dinero de un concierto. */
public enum CostSubcategory {
    ARTIST_FEE,
    VENUE_RENTAL,
    PRODUCTION,
    INSURANCE,
    VAT_TAX,
    SGAE_ROYALTIES,
    TICKETING_COMMISSION,
    BAR_PERCENTAGE,
    OTHER;

    /**
     * Sobre qué va un coste en porcentaje: la comisión de venta, sobre lo que paga el público; el resto (SGAE, sala, artista), sobre la
     * taquilla sin IVA.
     */
    public boolean isChargedOnTicketPrice() {
        return this == TICKETING_COMMISSION;
    }
}
