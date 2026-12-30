package com.gresk.modules.passport.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.passport.api.event.StampEarnedEvent;
import com.gresk.modules.passport.application.command.ConfigureEarlyAccessCommand;
import com.gresk.modules.passport.application.command.RegisterCheckInCommand;
import com.gresk.modules.passport.application.command.RevokeStampCommand;
import com.gresk.modules.passport.application.dto.EarlyAccessDetails;
import com.gresk.modules.passport.application.dto.PassportDetails;
import com.gresk.modules.passport.domain.exception.EarlyAccessAlreadyRedeemedException;
import com.gresk.modules.passport.domain.exception.EarlyAccessNotConfiguredException;
import com.gresk.modules.passport.domain.exception.EarlyAccessNotEligibleException;
import com.gresk.modules.passport.domain.exception.EarlyAccessQuotaExceededException;
import com.gresk.modules.passport.domain.exception.StampAlreadyRevokedException;
import com.gresk.modules.passport.domain.exception.StampNotFoundException;
import com.gresk.modules.passport.domain.model.BadgeType;
import com.gresk.modules.passport.domain.model.CulturalBadge;
import com.gresk.modules.passport.domain.model.EarlyAccessConfig;
import com.gresk.modules.passport.domain.model.LoyaltyLevel;
import com.gresk.modules.passport.domain.model.Stamp;
import com.gresk.modules.passport.domain.model.StampArtwork;
import com.gresk.modules.passport.domain.port.out.EarlyDiscoveryPort;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Los casos de uso del pasaporte con los puertos en memoria. */
class PassportServicesTest {

    private static final UUID ANA = UUID.randomUUID();
    private static final UUID PROMOTER = UUID.randomUUID();
    private static final Instant DATE = Instant.parse("2026-05-29T20:00:00Z");

    private final InMemoryPassports store = new InMemoryPassports();
    private final InMemoryBadges badges = new InMemoryBadges();
    private final EventApi events = mock(EventApi.class);
    private final EarlyDiscoveryPort discoveries = mock(EarlyDiscoveryPort.class);
    private final List<Object> published = new ArrayList<>();

    private final PassportLevels levels = new PassportLevels(store, store, (scope, user) -> {});
    private final RegisterCheckInService checkIn = new RegisterCheckInService(store, levels, new BadgeAwards(store, badges, discoveries), events,
            published::add);
    private final GetPassportService get = new GetPassportService(store, store, badges);
    private final RevokeStampService revoke = new RevokeStampService(store, levels);
    private final ConfigureEarlyAccessService configure = new ConfigureEarlyAccessService(store, events);
    private final RedeemEarlyAccessService redeem = new RedeemEarlyAccessService(store, store);

    @Test
    void quienNoHaIdoANadaTieneUnPasaporteBronceYVacio() {
        PassportDetails details = get.execute(ANA);

        assertThat(details.passport().getCurrentLevel()).isEqualTo(LoyaltyLevel.BRONZE);
        assertThat(details.stamps()).isEmpty();
        assertThat(details.badges()).isEmpty();
    }

    @Test
    void cadaEntradaDaUnSelloAunqueSeRepita() {
        RegisterCheckInCommand entry = new RegisterCheckInCommand(ANA, UUID.randomUUID(), concert("Girona", 100, DATE));
        checkIn.execute(entry);
        checkIn.execute(entry);

        assertThat(get.execute(ANA).stamps()).singleElement().satisfies(stamp -> {
            assertThat(stamp.getArtwork()).isEqualTo(new StampArtwork("cartel", "Bolo", "Sala", "Girona", DATE));
            assertThat(published).containsExactly(new StampEarnedEvent(stamp.getId(), ANA, entry.eventId()));
        });
        assertThat(types()).containsExactly(BadgeType.FIRST_CONCERT);
    }

    @Test
    void conTresSellosSubeAPlataYGanaLaInsigniaDeSalasPequenas() {
        attend("Girona", 300);
        attend("Girona", 300);
        assertThat(level()).isEqualTo(LoyaltyLevel.BRONZE);
        attend("Girona", 300);

        assertThat(level()).isEqualTo(LoyaltyLevel.SILVER);
        assertThat(types()).containsExactly(BadgeType.FIRST_CONCERT, BadgeType.LOCAL_GUARDIAN);
    }

    @Test
    void conTresCiudadesEsNomadaYLosAforosGrandesODesconocidosNoCuentanComoSalaPequena() {
        attend("Girona", 301);
        attend("Madrid", null);
        attend("Madrid", 5_000);
        assertThat(types()).containsExactly(BadgeType.FIRST_CONCERT);
        attend("Sevilla", 5_000);

        assertThat(types()).containsExactly(BadgeType.FIRST_CONCERT, BadgeType.NOMAD);
    }

    @Test
    void verAUnArtistaDescubiertoAntesDaSuInsignia() {
        UUID event = concert("Girona", 100, DATE);
        when(discoveries.hasUndergroundDiscoveryBefore(ANA, event, DATE)).thenReturn(true);

        checkIn.execute(new RegisterCheckInCommand(ANA, UUID.randomUUID(), event));

        assertThat(types()).contains(BadgeType.EARLY_DISCOVERER);
    }

    @Test
    void unConciertoSinSalaNiFechaTambienDaSello() {
        UUID event = UUID.randomUUID();
        when(events.get(event)).thenReturn(mock(EventView.class));

        checkIn.execute(new RegisterCheckInCommand(ANA, UUID.randomUUID(), event));

        assertThat(get.execute(ANA).stamps()).singleElement().extracting(Stamp::getVenueId).isNull();
        verifyNoInteractions(discoveries);
    }

    @Test
    void retirarUnSelloBajaElNivelPeroNoQuitaInsignias() {
        for (int i = 0; i < 3; i++) attend("Girona", 100);
        UUID stamp = get.execute(ANA).stamps().getFirst().getId();

        revoke.execute(new RevokeStampCommand(stamp, "FRAUD", "Entrada duplicada"));

        assertThat(level()).isEqualTo(LoyaltyLevel.BRONZE);
        assertThat(get.execute(ANA).stamps()).hasSize(2);
        assertThat(types()).hasSize(2);
        assertThatThrownBy(() -> revoke.execute(new RevokeStampCommand(stamp, "FRAUD", null))).isInstanceOf(StampAlreadyRevokedException.class);
        assertThatThrownBy(() -> revoke.execute(new RevokeStampCommand(UUID.randomUUID(), "FRAUD", null))).isInstanceOf(StampNotFoundException.class);
    }

    @Test
    void elAccesoAnticipadoPideNivelYSeCanjeaUnaVezHastaAgotarElCupo() {
        UUID event = UUID.randomUUID();
        assertThatThrownBy(() -> redeem.execute(ANA, event)).isInstanceOf(EarlyAccessNotConfiguredException.class);

        configure.execute(new ConfigureEarlyAccessCommand(PROMOTER, event, true, LoyaltyLevel.SILVER, 1));
        verify(events).getOwned(event, PROMOTER);
        assertThatThrownBy(() -> redeem.execute(ANA, event)).isInstanceOf(EarlyAccessNotEligibleException.class);

        for (int i = 0; i < 3; i++) attend("Girona", 100);
        redeem.execute(ANA, event);
        assertThatThrownBy(() -> redeem.execute(ANA, event)).isInstanceOf(EarlyAccessAlreadyRedeemedException.class);

        configure.execute(new ConfigureEarlyAccessCommand(PROMOTER, event, true, LoyaltyLevel.BRONZE, 1));
        assertThatThrownBy(() -> redeem.execute(UUID.randomUUID(), event)).isInstanceOf(EarlyAccessQuotaExceededException.class);
    }

    @Test
    void mientrasEstaActivoSoloCompraQuienLoHaCanjeado() {
        UUID event = UUID.randomUUID();
        UUID other = UUID.randomUUID();
        EarlyAccessService sale = new EarlyAccessService(store);
        GetEarlyAccessService details = new GetEarlyAccessService(store);
        assertThat(sale.canBuy(ANA, event)).isTrue();
        assertThat(details.execute(event, ANA)).isEmpty();

        EarlyAccessConfig config = new EarlyAccessConfig(event, true, LoyaltyLevel.BRONZE, 5);
        store.save(config);
        redeem.execute(ANA, event);
        assertThat(sale.canBuy(ANA, event)).isTrue();
        assertThat(sale.canBuy(other, event)).isFalse();
        assertThat(details.execute(event, ANA)).contains(new EarlyAccessDetails(config, 4, true));
        assertThat(details.execute(event, null)).contains(new EarlyAccessDetails(config, 4, false));

        store.save(new EarlyAccessConfig(event, false, LoyaltyLevel.BRONZE, 0));
        assertThat(sale.canBuy(other, event)).isTrue();
        assertThat(details.execute(event, other)).get().extracting(EarlyAccessDetails::remaining).isEqualTo(0);
    }

    private void attend(String city, Integer capacity) {
        checkIn.execute(new RegisterCheckInCommand(ANA, UUID.randomUUID(), concert(city, capacity, DATE)));
    }

    private UUID concert(String city, Integer capacity, Instant date) {
        UUID id = UUID.randomUUID();
        EventView event = new EventView(id, PROMOTER, "Bolo", null, EventView.Status.PUBLISHED, date, Set.of(), null, null, new BigDecimal("10.00"), capacity, 0,
                new EventView.Venue(null, "Sala", city), "cartel", List.of(), null);
        when(events.get(id)).thenReturn(event);
        return id;
    }

    private LoyaltyLevel level() {
        return get.execute(ANA).passport().getCurrentLevel();
    }

    private List<BadgeType> types() {
        return get.execute(ANA).badges().stream().map(CulturalBadge::type).toList();
    }
}
