package com.gresk.modules.contract.domain.model.valueobject;

import java.math.BigDecimal;

/**
 * Uno de los pagos en que se divide el caché. En un borrador puede estar a medias.
 *
 * @param percentage parte del caché, de 0 a 100
 */
public record PaymentTerm(BigDecimal percentage, String description, String method, boolean paid) {}
