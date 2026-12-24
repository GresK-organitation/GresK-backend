package com.gresk.modules.expense.domain.model.valueobject;

import com.gresk.shared.domain.id.PromoterId;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Lo único que la promotora completa del caché de un artista. El importe se cambia en su contrato o en su liquidación.
 *
 * @param beneficiary el artista, para recordar su IBAN
 */
public record ArtistFeeExtras(UUID contractId, PromoterId promoterId, UUID showId, String beneficiary, String concept, BigDecimal vatRate,
                              BigDecimal withholdingRate, String iban, String note) {

    /** Limpia y comprueba los datos. */
    public static ArtistFeeExtras of(PromoterId promoterId, ExpenseLine fee, BigDecimal vatRate, BigDecimal withholdingRate, String iban, String note) {
        return new ArtistFeeExtras(fee.id(), promoterId, fee.showId(), fee.beneficiary(), fee.concept(), ExpenseFields.rate(vatRate, "IVA"),
                ExpenseFields.rate(withholdingRate, "retención"), Iban.normalize(iban), ExpenseFields.text(note, 500));
    }
}
