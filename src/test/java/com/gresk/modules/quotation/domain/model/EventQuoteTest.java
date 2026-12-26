package com.gresk.modules.quotation.domain.model;

import com.gresk.modules.quotation.domain.exception.QuoteAlreadyConfirmedException;
import com.gresk.modules.quotation.domain.exception.QuoteCurrencyMismatchException;
import com.gresk.modules.quotation.domain.exception.QuoteLineNotFoundException;
import com.gresk.modules.quotation.domain.model.valueobject.RiderType;
import com.gresk.modules.quotation.domain.model.valueobject.SupplierAssignment;
import com.gresk.modules.rider.api.FulfillmentSource;
import com.gresk.modules.rider.api.RiderItemCategory;
import com.gresk.modules.rider.api.RiderView;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.SupplierId;
import com.gresk.shared.domain.valueobject.Money;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EventQuoteTest {

    @Test
    void sinLineas_elTotalEsCeroEnSuMoneda() {
        assertThat(quote("USD").totalEstimatedCost()).isEqualTo(money("0", "USD"));
    }

    @ParameterizedTest
    @CsvSource({"3, 33.33, 99.99", "1, 0.01, 0.01", "1000, 0.35, 350.00", "7, 142.86, 1000.02", "9999, 9999999.99, 99989999900.01"})
    void subtotal_esPrecioPorCantidadAlCentimo(int quantity, String price, String expected) {
        EventQuote quote = quote("EUR", line(quantity, price));
        assertThat(quote.getLines().getFirst().subtotal("EUR").amount()).hasToString(expected);
        assertThat(quote.totalEstimatedCost().amount()).hasToString(expected);
    }

    @Test
    void total_esLaSumaExactaDeLosSubtotales() {
        QuoteLine[] lines = Stream.generate(() -> line(3, "0.10")).limit(100).toArray(QuoteLine[]::new);
        assertThat(quote("EUR", lines).totalEstimatedCost()).isEqualTo(money("30.00", "EUR"));
    }

    @Test
    void unaLineaSinProveedor_cuentaCero() {
        assertThat(quote("EUR", line(2, "50"), line(6, null)).totalEstimatedCost()).isEqualTo(money("100", "EUR"));
    }

    @Test
    void create_conUnPrecioEnOtraMoneda_noVale() {
        assertThatThrownBy(() -> quote("USD", line(1, "50"))).isInstanceOf(QuoteCurrencyMismatchException.class);
    }

    @Test
    void assignSupplier_sustituyeElPrecioSoloDeEsaLinea() {
        EventQuote quote = quote("EUR", line(2, "50"), line(3, null));
        UUID second = quote.getLines().get(1).id();
        quote.assignSupplier(second, assignment(money("10.10", "EUR")));
        assertThat(quote.totalEstimatedCost()).isEqualTo(money("130.30", "EUR"));
        quote.assignSupplier(second, assignment(money("1", "EUR")));
        assertThat(quote.totalEstimatedCost()).isEqualTo(money("103", "EUR"));
        assertThat(quote.getLines()).extracting(QuoteLine::quantity).containsExactly(2, 3);
    }

    @Test
    void assignSupplier_enOtraMonedaOEnUnaLineaQueNoEsSuya_noCambiaNada() {
        EventQuote quote = quote("EUR", line(2, "50"));
        assertThatThrownBy(() -> quote.assignSupplier(quote.getLines().getFirst().id(), assignment(money("1", "USD"))))
                .isInstanceOf(QuoteCurrencyMismatchException.class);
        assertThatThrownBy(() -> quote.assignSupplier(UUID.randomUUID(), assignment(money("1", "EUR")))).isInstanceOf(QuoteLineNotFoundException.class);
        assertThat(quote.totalEstimatedCost()).isEqualTo(money("100", "EUR"));
    }

    @Test
    void confirmada_yaNoSeCambia() {
        EventQuote quote = quote("EUR", line(2, "50"));
        quote.confirm();
        assertThat(quote.getStatus()).isEqualTo(QuoteStatus.CONFIRMED);
        assertThatThrownBy(quote::confirm).isInstanceOf(QuoteAlreadyConfirmedException.class);
        assertThatThrownBy(() -> quote.assignSupplier(quote.getLines().getFirst().id(), assignment(money("1", "EUR"))))
                .isInstanceOf(QuoteAlreadyConfirmedException.class);
        assertThat(quote.totalEstimatedCost()).isEqualTo(money("100", "EUR"));
    }

    @Test
    void riderType_segunLaCategoria() {
        assertThat(RiderType.of(RiderItemCategory.SOUND_PA)).isEqualTo(RiderType.TECHNICAL);
        assertThat(RiderType.of(RiderItemCategory.DIET)).isEqualTo(RiderType.HOSPITALITY);
        assertThat(RiderType.of(RiderItemCategory.OTHER)).isEqualTo(RiderType.TECHNICAL);
    }

    @Test
    void usoDeUnProveedor_multiplicaPorLaCantidad() {
        assertThat(new SupplierUsageLine(UUID.randomUUID(), "Bolo", null, "Agua", 6, money("0.35", "EUR")).subtotal()).isEqualTo(money("2.10", "EUR"));
    }

    private static EventQuote quote(String currency, QuoteLine... lines) {
        return EventQuote.create(EventId.generate(), PromoterId.generate(), currency, List.of(lines));
    }

    private static QuoteLine line(int quantity, String price) {
        QuoteLine line = QuoteLine.from(UUID.randomUUID(), new RiderView.Item(UUID.randomUUID(), RiderItemCategory.SOUND_PA, "PA", quantity,
                FulfillmentSource.UNRESOLVED));
        return price == null ? line : line.assignedTo(assignment(money(price, "EUR")));
    }

    private static SupplierAssignment assignment(Money unitCost) {
        return new SupplierAssignment(SupplierId.generate(), UUID.randomUUID(), unitCost);
    }

    private static Money money(String amount, String currency) {
        return Money.of(new BigDecimal(amount), currency);
    }
}
