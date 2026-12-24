package com.gresk.modules.contract.domain.model.valueobject;

import com.gresk.modules.contract.domain.exception.InvalidContractDataException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.List;
import java.util.Locale;

/**
 * Lo que se paga, cuándo y con qué retención.
 *
 * @param feeAmount      caché; {@code null} si no se ha indicado
 * @param feeCurrency    ISO 4217; EUR si no se indica
 * @param withholdingTax {@code null} si no se ha indicado
 */
public record FinancialTerms(BigDecimal feeAmount, String feeCurrency, List<PaymentTerm> paymentTerms, WithholdingTax withholdingTax) {

    public static final String DEFAULT_CURRENCY = "EUR";

    public FinancialTerms {
        if (feeAmount != null && feeAmount.signum() < 0) throw new InvalidContractDataException("El caché no puede ser negativo.");
        feeAmount = rounded(feeAmount);
        feeCurrency = currency(feeCurrency);
        paymentTerms = paymentTerms == null ? List.of() : List.copyOf(paymentTerms);
    }

    /** {@code null} si no hay nada pactado: la moneda sola no cuenta. */
    public FinancialTerms orNull() {
        boolean noWithholding = withholdingTax == null || !withholdingTax.applies();
        return feeAmount == null && paymentTerms.isEmpty() && noWithholding ? null : this;
    }

    static BigDecimal rounded(BigDecimal amount) {
        return amount == null ? null : amount.setScale(2, RoundingMode.HALF_EVEN);
    }

    private static String currency(String code) {
        if (code == null || code.isBlank()) return DEFAULT_CURRENCY;
        try {
            return Currency.getInstance(code.trim().toUpperCase(Locale.ROOT)).getCurrencyCode();
        } catch (IllegalArgumentException e) {
            throw new InvalidContractDataException("La moneda " + code + " no existe.");
        }
    }
}
