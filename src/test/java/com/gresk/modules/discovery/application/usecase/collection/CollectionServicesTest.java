package com.gresk.modules.discovery.application.usecase.collection;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.artist.api.ArtistView;
import com.gresk.modules.discovery.application.dto.RegisteredDiscovery;
import com.gresk.modules.discovery.application.dto.UserDiscoveryView;
import com.gresk.modules.discovery.application.usecase.InMemoryDiscovery;
import com.gresk.modules.discovery.domain.exception.ArtistNotFoundException;
import com.gresk.modules.discovery.domain.exception.DailyDiscoveryCapExceededException;
import com.gresk.modules.discovery.domain.model.collection.DiscoverySource;
import com.gresk.modules.discovery.domain.model.collection.EarlyStamp;
import com.gresk.modules.discovery.domain.model.profile.ArtistDiscoveryProfile;
import com.gresk.modules.discovery.domain.model.profile.CommunitySignals;
import com.gresk.modules.discovery.domain.model.profile.DiscoveryProfileSignals;
import com.gresk.modules.discovery.domain.model.profile.SizeTier;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CollectionServicesTest {

    private final InMemoryDiscovery db = new InMemoryDiscovery();
    private final ArtistApi artists = mock(ArtistApi.class);
    private final Map<ArtistId, Instant> attendance = new HashMap<>();
    private final UserDiscoveryViews views = new UserDiscoveryViews(artists, db.profiles, (user, ids) -> attendance);
    private final RegisterDiscoveryService register = new RegisterDiscoveryService((scope, user) -> {}, db.discoveries, db.profiles, artists, views);
    private final RemoveDiscoverySourceService remove = new RemoveDiscoverySourceService((scope, user) -> {}, db.discoveries);
    private final ListMyDiscoveriesService list = new ListMyDiscoveriesService(db.discoveries, views);
    private final UserId fan = UserId.of(UUID.randomUUID());

    private ArtistId artist() {
        ArtistId id = ArtistId.generate();
        ArtistView view = new ArtistView(id.value(), "Mourn", null);
        when(artists.find(id.value())).thenReturn(Optional.of(view));
        when(artists.findAll(List.of(id.value()))).thenReturn(List.of(view));
        return id;
    }

    private void popularity(ArtistId artist, int popularity) {
        db.profiles.save(ArtistDiscoveryProfile.notCalculated(artist, Instant.now())
                .recalculate(new DiscoveryProfileSignals(popularity, new CommunitySignals(0, 0, 0), 0, 0, 0, null)));
    }

    @Test
    void laPrimeraVezGuardaElTamano_yDespuesSoloSumaLaAccion() {
        ArtistId artist = artist();
        popularity(artist, 10);
        RegisteredDiscovery first = register.execute(fan, artist, DiscoverySource.SAVE);
        assertThat(first.created()).isTrue();
        assertThat(first.discovery().artistName()).isEqualTo("Mourn");

        popularity(artist, 50);
        RegisteredDiscovery second = register.execute(fan, artist, DiscoverySource.LISTEN);
        assertThat(second.created()).isFalse();
        assertThat(second.discovery().discovery().getSizeTierAtDiscovery()).isEqualTo(SizeTier.MICRO);
        assertThat(second.discovery().sizeTierNow()).isEqualTo(SizeTier.GROWING);
        assertThat(second.discovery().earlyStamp()).isEqualTo(EarlyStamp.GREW);

        attendance.put(artist, Instant.now().plusSeconds(60));
        remove.execute(fan, artist, DiscoverySource.SAVE);
        UserDiscoveryView listed = list.execute(fan, PageQuery.of(0, 20)).content().getFirst();
        assertThat(listed.earlyStamp()).isEqualTo(EarlyStamp.ATTENDED);
        assertThat(listed.discovery().getSources()).containsExactly(DiscoverySource.LISTEN);
    }

    @Test
    void unArtistaQueNoExisteOElTopeDiario_noSeApuntan() {
        assertThatThrownBy(() -> register.execute(fan, ArtistId.generate(), DiscoverySource.SAVE)).isInstanceOf(ArtistNotFoundException.class);
        for (int i = 0; i < RegisterDiscoveryService.DAILY_CAP; i++) register.execute(fan, artist(), DiscoverySource.SAVE);
        ArtistId oneMore = artist();
        assertThatThrownBy(() -> register.execute(fan, oneMore, DiscoverySource.SAVE)).isInstanceOf(DailyDiscoveryCapExceededException.class);
        assertThat(list.execute(fan, PageQuery.of(0, 20)).total()).isEqualTo(RegisterDiscoveryService.DAILY_CAP);
    }

    @Test
    void quitarUnaAccionDeAlgoNoDescubierto_noHaceNada() {
        remove.execute(fan, ArtistId.generate(), DiscoverySource.SAVE);
        assertThat(list.execute(fan, PageQuery.of(0, 20)).content()).isEmpty();
    }
}
