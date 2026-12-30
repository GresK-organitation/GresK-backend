package com.gresk.modules.finance.domain.model.valueobject;

/** Sobre qué se calcula el porcentaje del artista. Lo dice su contrato. */
public enum PercentageBase {
    /** Lo habitual: la taquilla sin IVA y sin la comisión de venta. */
    NET_BOX_OFFICE,
    /** La taquilla sin IVA. */
    BOX_OFFICE_WITHOUT_VAT,
    /** La taquilla con su IVA, sin descontar nada. */
    GROSS_BOX_OFFICE;

    public boolean deductsVat() {
        return this != GROSS_BOX_OFFICE;
    }

    public boolean deductsCommission() {
        return this == NET_BOX_OFFICE;
    }
}
