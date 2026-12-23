package com.gresk.modules.finance.api;

import com.gresk.shared.domain.valueobject.Money;

import java.util.UUID;

/** Anotar pagos a los artistas. Si con el pago queda saldada su liquidación, esta pasa a pagada. */
public interface ArtistPaymentApi {

    /**
     * Paga un plazo pendiente.
     *
     * @throws com.gresk.shared.domain.exception.NotFoundException     {@code PAYMENT_INSTALLMENT_NOT_FOUND} si no existe o es de otra promotora
     * @throws com.gresk.shared.domain.exception.BusinessRuleException {@code INVALID_INSTALLMENT_STATUS_TRANSITION} si no está pendiente
     */
    void payInstallment(UUID installmentId, UUID promoterId, ArtistPayment payment);

    /**
     * Anota lo que queda del caché como un plazo del contrato y lo paga.
     *
     * @param settlementId la liquidación a la que corresponde; {@code null} si aún no tiene
     */
    void payRemainingFee(UUID contractId, UUID settlementId, UUID promoterId, Money amount, ArtistPayment payment);
}
