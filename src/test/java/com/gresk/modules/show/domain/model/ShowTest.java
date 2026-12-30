package com.gresk.modules.show.domain.model;

import com.gresk.modules.show.domain.exception.IncompleteShowException;
import com.gresk.modules.show.domain.exception.InvalidShowDataException;
import com.gresk.modules.show.domain.exception.InvalidShowStatusTransitionException;
import com.gresk.modules.show.domain.exception.ShowAlreadySettledException;
import com.gresk.modules.show.domain.exception.VenueCapacityExceededException;
import com.gresk.modules.show.domain.exception.VenueHoldExpiredException;
import com.gresk.modules.show.domain.model.valueobject.FinancialSimulation;
import com.gresk.modules.show.domain.model.valueobject.HoldWindow;
import com.gresk.modules.show.domain.model.valueobject.RevenueAssumptions;
import com.gresk.modules.show.domain.model.valueobject.SettlementSummary;
import com.gresk.modules.show.domain.model.valueobject.VenueBooking;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.VenueId;
import com.gresk.shared.domain.valueobject.Percentage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ShowTest {

    private static final Instant DATE = Instant.parse("2030-05-01T20:00:00Z");
    private static final VenueBooking VENUE = new VenueBooking(VenueId.generate(), "Sala", "PISTA", "Pista", 500, null, null, null, null, null);
    private static final FinancialSimulation SIMULATION = new FinancialSimulation(List.of(),
            new RevenueAssumptions(BigDecimal.TEN, Percentage.of(80), "EUR"));

    private final Show show = Show.create(PromoterId.of(UUID.randomUUID()), "Gira", DATE);

    private Show in(ShowStatus status) {
        return Show.reconstitute(show.getId(), show.getPromoterId(), show.getCreatedAt(), "Gira", DATE, VENUE, null, SIMULATION, status,
                null, UUID.randomUUID(), null, show.getUpdatedAt());
    }

    private static HoldWindow hold(long hoursAgo, long hours) {
        Instant start = Instant.now().minus(Duration.ofHours(hoursAgo));
        return new HoldWindow(start, start.plus(Duration.ofHours(hours)));
    }

    @Test
    void crear_necesitaNombreYEmpiezaEnBorrador() {
        assertThat(show.getStatus()).isEqualTo(ShowStatus.BORRADOR);
        assertThatThrownBy(() -> Show.create(show.getPromoterId(), " ", null)).isInstanceOf(InvalidShowDataException.class);
        assertThatThrownBy(() -> show.updateDetails(null, DATE)).isInstanceOf(InvalidShowDataException.class);
    }

    @ParameterizedTest
    @CsvSource({
            "BORRADOR,     'OPCION_HOLD CONFIRMADO CANCELADO'", "OPCION_HOLD,  'BORRADOR CONFIRMADO CANCELADO'",
            "CONFIRMADO,   'EN_VENTA CANCELADO'",               "EN_VENTA,     'EN_EJECUCION CANCELADO'",
            "EN_EJECUCION, 'FINALIZADO'",                       "FINALIZADO,   'LIQUIDADO'",
            "LIQUIDADO,    ''",                                 "CANCELADO,    ''"})
    void estados_soloAdmitenSusTransiciones(ShowStatus from, String targets) {
        for (ShowStatus target : ShowStatus.values()) {
            assertThat(from.canTransitionTo(target)).as("%s -> %s", from, target)
                    .isEqualTo(List.of(targets.split(" ")).contains(target.name()));
        }
    }

    @Test
    void recorrido_deBorradorALiquidado() {
        assertThatThrownBy(() -> show.placeHold(hold(0, 24))).isInstanceOf(IncompleteShowException.class);
        show.selectVenue(VENUE);
        show.simulate(SIMULATION);
        show.placeHold(hold(0, 24));
        show.confirm();
        assertThat(show.getHoldWindow()).isNull();
        assertThatThrownBy(show::openSales).isInstanceOf(IncompleteShowException.class).hasMessageContaining("ficha pública");
        show.attachListing(UUID.randomUUID());
        show.openSales();
        show.startExecution();
        show.finish();
        show.settle(SettlementSummary.of(320, new BigDecimal("6400.505"), new BigDecimal("3000")));

        assertThat(show.getStatus()).isEqualTo(ShowStatus.LIQUIDADO);
        assertThat(show.getSettlement().netResult()).isEqualTo("3400.50");
        assertThatThrownBy(() -> show.settle(show.getSettlement())).isInstanceOf(ShowAlreadySettledException.class);
    }

    @Test
    void confirmar_necesitaFechaRecintoYOpcionVigente() {
        Show undated = Show.create(show.getPromoterId(), "Sin fecha", null);
        assertThatThrownBy(undated::confirm).isInstanceOf(IncompleteShowException.class).hasMessageContaining("fecha");
        assertThatThrownBy(show::confirm).isInstanceOf(IncompleteShowException.class).hasMessageContaining("recinto");

        show.selectVenue(VENUE);
        show.placeHold(hold(2, 1));
        assertThatThrownBy(show::confirm).isInstanceOf(VenueHoldExpiredException.class);
    }

    @Test
    void opcionCaducada_vuelveABorradorSinRecinto() {
        show.selectVenue(VENUE);
        assertThat(show.hasExpiredHold(Instant.now())).isFalse();
        show.placeHold(hold(2, 1));
        assertThat(show.hasExpiredHold(Instant.now())).isTrue();

        show.expireHold();

        assertThat(show.getStatus()).isEqualTo(ShowStatus.BORRADOR);
        assertThat(show.getVenueBooking()).isNull();
        assertThat(show.getHoldWindow()).isNull();
    }

    @Test
    void confirmada_yaNoSeEditaPeroSiSuFichaDeVenta() {
        Show confirmed = in(ShowStatus.CONFIRMADO);

        assertThatThrownBy(() -> confirmed.updateDetails("Otra", DATE)).isInstanceOf(InvalidShowStatusTransitionException.class);
        assertThatThrownBy(() -> confirmed.selectVenue(VENUE)).isInstanceOf(InvalidShowStatusTransitionException.class);
        assertThatThrownBy(() -> confirmed.simulate(SIMULATION)).isInstanceOf(InvalidShowStatusTransitionException.class);
        confirmed.attachListing(UUID.randomUUID());
        assertThatThrownBy(() -> in(ShowStatus.EN_VENTA).attachListing(UUID.randomUUID()))
                .isInstanceOf(InvalidShowStatusTransitionException.class);
    }

    @Test
    void fichaDeVenta_noSuperaElAforo() {
        show.requireListingAllowed(100_000);   // aún sin recinto
        show.selectVenue(VENUE);
        show.requireListingAllowed(500);
        show.requireListingAllowed(null);
        assertThatThrownBy(() -> show.requireListingAllowed(501)).isInstanceOf(VenueCapacityExceededException.class);
    }

    @Test
    void cancelar_soloAntesDeEmpezar() {
        Show onSale = in(ShowStatus.EN_VENTA);
        onSale.cancel("Lluvia");
        assertThat(onSale.getCancellationReason()).isEqualTo("Lluvia");
        assertThatThrownBy(() -> in(ShowStatus.EN_EJECUCION).cancel(null)).isInstanceOf(InvalidShowStatusTransitionException.class);
    }

    @Test
    void abrirVenta_necesitaLaSimulacion() {
        Show unsimulated = Show.create(show.getPromoterId(), "Sin cuentas", DATE);
        unsimulated.selectVenue(VENUE);
        unsimulated.confirm();
        assertThatThrownBy(unsimulated::openSales).isInstanceOf(IncompleteShowException.class).hasMessageContaining("simulación");
    }
}
