package com.gresk.modules.musicdna.application.usecase;

import com.gresk.modules.musicdna.domain.exception.MusicDnaCardNotFoundException;
import com.gresk.modules.musicdna.domain.exception.MusicDnaNotShareableException;
import com.gresk.modules.musicdna.domain.model.MusicDnaCard;
import com.gresk.modules.musicdna.domain.model.MusicDnaFixtures;
import com.gresk.modules.musicdna.domain.model.ShareChannel;
import com.gresk.modules.musicdna.domain.model.UserMusicDna;
import com.gresk.shared.domain.id.UserId;
import com.gresk.support.FakeImageStorage;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MusicDnaCardServicesTest {

    private final InMemoryMusicDna db = new InMemoryMusicDna();
    private final FakeImageStorage images = new FakeImageStorage();
    private final List<ShareChannel> shares = new ArrayList<>();
    private final GenerateMusicDnaCardService generate = new GenerateMusicDnaCardService(db, db.cards, dna -> new byte[] {1}, images);
    private final RecordMusicDnaCardShareService share = new RecordMusicDnaCardShareService(db.cards, (card, channel, day) -> shares.add(channel));
    private final UserId fan = UserId.of(UUID.randomUUID());

    @Test
    void sinAdnOConPocosConciertosNoHayCarta() {
        assertThatThrownBy(() -> generate.execute(fan)).isInstanceOf(MusicDnaNotShareableException.class);
        db.save(MusicDnaFixtures.dna(fan, 2));
        assertThatThrownBy(() -> generate.execute(fan)).isInstanceOf(MusicDnaNotShareableException.class);
        assertThat(images.uploads()).isZero();
    }

    @Test
    void laMismaCartaMientrasElAdnNoCambie_yLaAnteriorSigueValiendo() {
        UserMusicDna dna = MusicDnaFixtures.dna(fan, 4);
        db.save(dna);
        MusicDnaCard first = generate.execute(fan);
        assertThat(generate.execute(fan)).isEqualTo(first);
        db.save(MusicDnaFixtures.calculatedAt(dna, Instant.now().plusSeconds(60)));
        MusicDnaCard second = generate.execute(fan);
        assertThat(images.stored()).containsExactly(first.imageAssetId().value(), second.imageAssetId().value());
        assertThat(new GetSharedMusicDnaCardService(db.cards).execute(first.shareToken())).isEqualTo(first);
    }

    @Test
    void siLaCartaNoSePuedeGuardar_laImagenNoSeQuedaHuerfana() {
        db.save(MusicDnaFixtures.dna(fan, 4));
        db.cards.failure = new IllegalStateException("la base de datos no responde");
        assertThatThrownBy(() -> generate.execute(fan)).isSameAs(db.cards.failure);
        assertThat(images.uploads()).isEqualTo(1);
        assertThat(images.stored()).isEmpty();
    }

    @Test
    void compartirUnaCarta() {
        db.save(MusicDnaFixtures.dna(fan, 4));
        share.execute(generate.execute(fan).shareToken(), ShareChannel.WHATSAPP);
        assertThat(shares).containsExactly(ShareChannel.WHATSAPP);
        assertThatThrownBy(() -> share.execute("no-existe", ShareChannel.GENERIC)).isInstanceOf(MusicDnaCardNotFoundException.class);
        assertThatThrownBy(() -> new GetSharedMusicDnaCardService(db.cards).execute("no-existe")).isInstanceOf(MusicDnaCardNotFoundException.class);
    }
}
