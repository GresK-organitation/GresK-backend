package com.gresk.modules.musicdna.application.usecase;

import com.gresk.modules.musicdna.domain.exception.MusicDnaNotFoundException;
import com.gresk.modules.musicdna.domain.model.DnaDataSufficiency;
import com.gresk.modules.musicdna.domain.model.MusicDnaFixtures;
import com.gresk.modules.musicdna.domain.model.UserMusicDna;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaSignalsPort;
import com.gresk.shared.domain.id.UserId;
import com.gresk.support.FakeSocial;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MusicDnaServicesTest {

    private final InMemoryMusicDna db = new InMemoryMusicDna();
    private final FakeSocial social = new FakeSocial();
    private final MusicDnaSignalsPort signals = mock(MusicDnaSignalsPort.class);
    private final List<UserId> refreshed = new ArrayList<>();
    private final CalculateUserMusicDnaService calculate = new CalculateUserMusicDnaService((scope, user) -> {}, signals, db);
    private final RefreshUserMusicDnaService refresh = new RefreshUserMusicDnaService((scope, user) -> {}, db, calculate);
    private final GetMyMusicDnaService getMine = new GetMyMusicDnaService(db, refreshed::add);
    private final GetMyMusicDnaHistoryService history = new GetMyMusicDnaHistoryService(db);
    private final UserId fan = UserId.of(UUID.randomUUID());

    MusicDnaServicesTest() {
        when(signals.findSignals(fan)).thenReturn(MusicDnaFixtures.reviews(4));
    }

    private void savedDaysAgo(int days) {
        db.save(MusicDnaFixtures.calculatedAt(MusicDnaFixtures.dna(fan, 1), Instant.now().minus(Duration.ofDays(days))));
    }

    @Test
    void sinAdn_ponerloAlDiaLoCalcula_yVolverAHacerloNoRepite() {
        assertThat(getMine.execute(fan)).isEmpty();
        refresh.execute(fan);
        refresh.execute(fan);
        assertThat(getMine.execute(fan)).get().extracting(UserMusicDna::dataSufficiency).isEqualTo(DnaDataSufficiency.EMERGING);
        assertThat(history.execute(fan, 12)).hasSize(1);
        assertThat(refreshed).isEmpty();
    }

    @Test
    void anticuado_seDevuelveIgualYSePoneAlDiaDespues() {
        savedDaysAgo(31);
        assertThat(getMine.execute(fan)).get().extracting(UserMusicDna::dataSufficiency).isEqualTo(DnaDataSufficiency.INSUFFICIENT);
        assertThat(refreshed).containsExactly(fan);
        refresh.execute(fan);
        assertThat(history.execute(fan, 12)).hasSize(2);
    }

    @Test
    void elHistoricoVaDe1A52() {
        for (int i = 0; i < 60; i++) savedDaysAgo(i);
        assertThat(history.execute(fan, 0)).hasSize(1);
        assertThat(history.execute(fan, 500)).hasSize(52);
    }

    @Test
    void elDeOtraPersona() {
        GetUserMusicDnaService getOther = new GetUserMusicDnaService(db, social);
        UserId viewer = UserId.of(UUID.randomUUID());
        assertThatThrownBy(() -> getOther.execute(fan, viewer)).isInstanceOf(MusicDnaNotFoundException.class);
        savedDaysAgo(1);
        assertThat(getOther.execute(fan, viewer).userId()).isEqualTo(fan);
    }

    @Test
    void elDeUnaCuentaPrivadaSoloLoVeQuienLaSigue() {
        GetUserMusicDnaService getOther = new GetUserMusicDnaService(db, social);
        UserId viewer = UserId.of(UUID.randomUUID());
        savedDaysAgo(1);
        social.makePrivate(fan.value());
        assertThatThrownBy(() -> getOther.execute(fan, viewer)).isInstanceOf(MusicDnaNotFoundException.class);
        assertThat(getOther.execute(fan, fan).userId()).isEqualTo(fan);
        social.follow(viewer.value(), fan.value());
        assertThat(getOther.execute(fan, viewer).userId()).isEqualTo(fan);
    }

    @Test
    void elRecalculoSemanalSigueAunqueUnaPersonaFalle() {
        UserId broken = UserId.of(UUID.randomUUID());
        when(signals.findSignals(broken)).thenThrow(new IllegalStateException("la base de datos no responde"));
        when(signals.findUsersActiveSince(any())).thenReturn(List.of(broken, fan));
        new RecalculateActiveUsersMusicDnaService(signals, calculate).execute();
        assertThat(db.findByUserId(fan)).isPresent();
    }
}
