package com.gresk.modules.contract.domain.service;

import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.valueobject.ContractParty;
import com.gresk.modules.contract.domain.model.valueobject.PerformanceDetails;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Currency;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Los datos que se escriben entre corchetes en una cláusula («[Recinto]») y se sustituyen al mostrar
 * el contrato. La misma lista está en el frontend (components/promoter/contract/tokens.ts).
 */
public final class ContractTokens {

    private static final Locale ES = Locale.of("es", "ES");
    private static final DateTimeFormatter LONG_DATE = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", ES);
    private static final String BLANK = "________";

    private ContractTokens() {}

    public static String resolve(String text, Contract contract, String artistName) {
        if (text == null || text.indexOf('[') < 0) return text;
        String result = text;
        for (var token : values(contract, artistName).entrySet()) {
            String value = token.getValue();
            result = result.replace("[" + token.getKey() + "]", value == null || value.isBlank() ? BLANK : value);
        }
        return result;
    }

    public static String longDate(LocalDate date) {
        return date == null ? null : date.format(LONG_DATE);
    }

    public static String money(java.math.BigDecimal amount, String currency) {
        if (amount == null) return null;
        NumberFormat format = NumberFormat.getCurrencyInstance(ES);
        format.setCurrency(Currency.getInstance(currency == null ? "EUR" : currency));
        return format.format(amount);
    }

    private static Map<String, String> values(Contract c, String artistName) {
        ContractParty a = c.getPartyA();
        ContractParty b = c.getPartyB();
        PerformanceDetails p = c.getPerformanceDetails();
        var money = c.getFinancialTerms();
        Map<String, String> m = new LinkedHashMap<>();
        m.put("Tu empresa", a == null ? null : a.name());
        m.put("NIF de tu empresa", a == null ? null : a.taxId());
        m.put("Contraparte", b == null ? null : b.name());
        m.put("NIF de la contraparte", b == null ? null : b.taxId());
        m.put("Artista", artistName != null ? artistName : b == null ? null : b.name());
        m.put("Recinto", p == null ? null : p.venue());
        m.put("Fecha de la actuación", p == null ? null : longDate(p.eventDate()));
        m.put("Hora", p == null ? null : p.showTime());
        m.put("Duración", p == null || p.durationMinutes() == null ? null : p.durationMinutes() + " minutos");
        m.put("Caché", money == null ? null : money(money.feeAmount(), money.feeCurrency()));
        m.put("Ciudad de firma", c.getContractCity());
        m.put("Jurisdicción", c.getJurisdiction());
        return m;
    }
}
