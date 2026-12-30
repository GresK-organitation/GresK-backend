package com.gresk.modules.quotation.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.quotation.application.dto.SupplierSuggestion;
import com.gresk.modules.quotation.domain.exception.EventHasNoArtistException;
import com.gresk.modules.quotation.domain.exception.EventQuoteAlreadyExistsException;
import com.gresk.modules.quotation.domain.exception.EventQuoteNotFoundException;
import com.gresk.modules.quotation.domain.model.EventQuote;
import com.gresk.modules.quotation.domain.model.QuoteLine;
import com.gresk.modules.quotation.domain.model.QuoteStatus;
import com.gresk.modules.quotation.domain.port.out.EventQuoteRepository;
import com.gresk.modules.quotation.domain.port.out.SupplierUsageQueryPort;
import com.gresk.modules.rider.api.FulfillmentSource;
import com.gresk.modules.rider.api.RiderApi;
import com.gresk.modules.rider.api.RiderItemCategory;
import com.gresk.modules.rider.api.RiderView;
import com.gresk.modules.supplier.api.SupplierApi;
import com.gresk.modules.supplier.api.SupplierCategory;
import com.gresk.modules.supplier.api.SupplierOfferView;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.SupplierId;
import com.gresk.shared.domain.valueobject.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class QuotationServicesTest {

    private static final UUID PROMOTER = UUID.randomUUID();
    private static final UUID EVENT = UUID.randomUUID();
    private static final UUID HEADLINER = UUID.randomUUID();

    private final InMemoryQuotes quotes = new InMemoryQuotes();
    private final EventApi events = mock(EventApi.class);
    private final RiderApi riders = mock(RiderApi.class);
    private final SupplierApi suppliers = mock(SupplierApi.class);
    private final QuoteLookup lookup = new QuoteLookup(quotes);
    private final GenerateEventQuoteService generate = new GenerateEventQuoteService(quotes, events, riders);
    private final SuggestSuppliersService suggest = new SuggestSuppliersService(lookup, suppliers);
    private final AssignSupplierService assign = new AssignSupplierService(lookup, quotes, suppliers);
    private final ConfirmEventQuoteService confirm = new ConfirmEventQuoteService(lookup, quotes);

    @BeforeEach
    void concierto() {
        when(events.getOwned(EVENT, PROMOTER)).thenReturn(event(List.of(HEADLINER, UUID.randomUUID())));
        when(riders.findLatestPublished(HEADLINER, PROMOTER)).thenReturn(Optional.empty());
    }

    @ParameterizedTest
    @CsvSource({"SOUND_PA, SOUND", "MICROPHONE, SOUND", "BACKLINE, BACKLINE_RENTAL", "LIGHTING, LIGHTING", "STAGE, STAGING", "CATERING, CATERING",
            "DIET, CATERING", "ACCOMMODATION, ACCOMMODATION", "TRANSPORT, TRANSPORT", "DRESSING_ROOM, OTHER", "OTHER, OTHER"})
    void sugerir_buscaCadaItemEntreLosProveedoresDeSuCategoria_sinAsignarlo(RiderItemCategory asked, SupplierCategory offered) {
        SupplierOfferView offer = offer("12.50");
        rider(item(asked, 4));
        when(suppliers.findCheapestOffers(PROMOTER, "EUR")).thenReturn(Map.of(offered, offer));
        EventQuote quote = generate.execute(EVENT, PROMOTER, "EUR");
        assertThat(quote.totalEstimatedCost()).isEqualTo(euros("0"));
        assertThat(suggest.execute(EVENT, PROMOTER)).containsExactly(new SupplierSuggestion(quote.getLines().getFirst().id(), offer));
    }

    @Test
    void generar_conservaElOrdenDelRiderYNoEligeProveedor() {
        rider(item(RiderItemCategory.TRANSPORT, 1), item(RiderItemCategory.CATERING, 2));
        EventQuote quote = generate.execute(EVENT, PROMOTER, "EUR");
        assertThat(quote.getLines()).extracting(QuoteLine::category).containsExactly(RiderItemCategory.TRANSPORT, RiderItemCategory.CATERING);
        assertThat(quote.getLines()).extracting(QuoteLine::assignment).containsOnlyNulls();
        when(suppliers.findCheapestOffers(PROMOTER, "EUR")).thenReturn(Map.of());
        assertThat(suggest.execute(EVENT, PROMOTER)).isEmpty();
    }

    @Test
    void generar_sinRider_saleVacia_ySoloUnaVez() {
        assertThat(generate.execute(EVENT, PROMOTER, "EUR").getLines()).isEmpty();
        assertThatThrownBy(() -> generate.execute(EVENT, PROMOTER, "EUR")).isInstanceOf(EventQuoteAlreadyExistsException.class);
    }

    @Test
    void generar_sinArtista_noSePuede() {
        when(events.getOwned(EVENT, PROMOTER)).thenReturn(event(List.of()));
        assertThatThrownBy(() -> generate.execute(EVENT, PROMOTER, "EUR")).isInstanceOf(EventHasNoArtistException.class);
    }

    @Test
    void asignarYConfirmar_quedanGuardados() {
        rider(item(RiderItemCategory.SOUND_PA, 2));
        UUID line = generate.execute(EVENT, PROMOTER, "EUR").getLines().getFirst().id();
        SupplierOfferView offer = offer("99.99");
        when(suppliers.getOffer(offer.supplierId(), offer.catalogItemId(), PROMOTER)).thenReturn(offer);
        when(suppliers.findCheapestOffers(PROMOTER, "EUR")).thenReturn(Map.of(SupplierCategory.SOUND, offer));
        assign.execute(EVENT, PROMOTER, line, offer.supplierId(), offer.catalogItemId());
        assertThat(suggest.execute(EVENT, PROMOTER)).as("lo que ya está elegido no se sugiere").isEmpty();
        confirm.execute(EVENT, PROMOTER);
        EventQuote saved = new GetEventQuoteService(lookup).execute(EVENT, PROMOTER);
        assertThat(saved.totalEstimatedCost()).isEqualTo(euros("199.98"));
        assertThat(saved.getStatus()).isEqualTo(QuoteStatus.CONFIRMED);
    }

    @Test
    void ajena_esComoSiNoExistiera() {
        generate.execute(EVENT, PROMOTER, "EUR");
        UUID other = UUID.randomUUID();
        assertThatThrownBy(() -> new GetEventQuoteService(lookup).execute(EVENT, other)).isInstanceOf(EventQuoteNotFoundException.class);
        assertThatThrownBy(() -> confirm.execute(EVENT, other)).isInstanceOf(EventQuoteNotFoundException.class);
        assertThatThrownBy(() -> assign.execute(EVENT, other, EVENT, EVENT, EVENT)).isInstanceOf(EventQuoteNotFoundException.class);
    }

    @Test
    void uso_soloDeLaPromotoraQuePregunta() {
        SupplierUsageQueryPort usage = mock(SupplierUsageQueryPort.class);
        PageQuery page = PageQuery.of(0, 20);
        UUID supplier = UUID.randomUUID();
        when(usage.summarize(PromoterId.of(PROMOTER), page)).thenReturn(new PageResult<>(List.of(), page, 7));
        when(usage.findLines(PromoterId.of(PROMOTER), SupplierId.of(supplier), page)).thenReturn(new PageResult<>(List.of(), page, 9));
        assertThat(new SummarizeSupplierUsageService(usage).execute(PROMOTER, page).total()).isEqualTo(7);
        assertThat(new ListSupplierUsageService(usage).execute(supplier, PROMOTER, page).total()).isEqualTo(9);
    }

    private void rider(RiderView.Item... items) {
        when(riders.findLatestPublished(HEADLINER, PROMOTER)).thenReturn(Optional.of(new RiderView(UUID.randomUUID(), List.of(items))));
    }

    private static RiderView.Item item(RiderItemCategory category, int quantity) {
        return new RiderView.Item(UUID.randomUUID(), category, category.name(), quantity, FulfillmentSource.UNRESOLVED);
    }

    private static SupplierOfferView offer(String price) {
        return new SupplierOfferView(UUID.randomUUID(), "Sonido Uno", UUID.randomUUID(), "PA", euros(price));
    }

    private static EventView event(List<UUID> artists) {
        return new EventView(EVENT, PROMOTER, "Bolo", null, EventView.Status.PUBLISHED, null, Set.of(), BigDecimal.TEN, "EUR", new BigDecimal("10.00"), 100, 0, null, null, artists, null);
    }

    private static Money euros(String amount) {
        return Money.of(new BigDecimal(amount), "EUR");
    }

    private static final class InMemoryQuotes implements EventQuoteRepository {

        private final Map<EventId, EventQuote> saved = new HashMap<>();

        @Override
        public EventQuote save(EventQuote quote) {
            saved.put(quote.getEventId(), quote);
            return quote;
        }

        @Override
        public Optional<EventQuote> findByEvent(EventId eventId, PromoterId promoterId) {
            return Optional.ofNullable(saved.get(eventId)).filter(quote -> quote.getPromoterId().equals(promoterId));
        }
    }
}
