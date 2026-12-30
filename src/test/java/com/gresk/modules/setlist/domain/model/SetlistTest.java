package com.gresk.modules.setlist.domain.model;

import com.gresk.modules.setlist.domain.exception.InvalidSetlistException;
import com.gresk.modules.setlist.domain.exception.SetlistSongNotFoundException;
import com.gresk.modules.setlist.domain.exception.SongAlreadyUpvotedException;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.UserId;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SetlistTest {

    private final Setlist setlist = Setlist.openFor(EventId.generate());
    private final UserId fan = UserId.of(UUID.randomUUID());

    private SetlistSongId propose(String track) {
        setlist.proposeSong(fan, new SongTitle("Mourn", track), null);
        return setlist.getSongs().getLast().id();
    }

    @Test
    void seOrdenaPorVotosYAIgualdadPorOrdenDePropuesta() {
        SetlistSongId first = propose("Una");
        SetlistSongId second = propose("Dos");
        SetlistSongId third = propose("Tres");
        setlist.upvote(third, fan);

        assertThat(setlist.getSongsRankedByUpvotes()).extracting(SetlistSong::id).containsExactly(third, first, second);
        assertThat(setlist.getSongs()).extracting(SetlistSong::position).containsExactly(0, 1, 2);
    }

    @Test
    void unVotoPorPersonaYCancion() {
        SetlistSongId song = propose("Una");
        setlist.upvote(song, fan);
        setlist.upvote(song, UserId.of(UUID.randomUUID()));

        assertThatThrownBy(() -> setlist.upvote(song, fan)).isInstanceOf(SongAlreadyUpvotedException.class);
        assertThatThrownBy(() -> setlist.upvote(SetlistSongId.generate(), fan)).isInstanceOf(SetlistSongNotFoundException.class);
        assertThat(setlist.getSongs().getFirst().upvotes()).isEqualTo(2);
    }

    @Test
    void confirmado_yaNoAdmiteNada() {
        assertThatThrownBy(setlist::confirm).isInstanceOf(InvalidSetlistException.class).hasMessageContaining("vacío");
        SetlistSongId song = propose("Una");
        setlist.confirm();

        assertThat(setlist.getStatus()).isEqualTo(SetlistStatus.CONFIRMED);
        List<ThrowingCallable> changes = List.of(() -> propose("Dos"), () -> setlist.upvote(song, fan), setlist::confirm);
        assertThat(changes).allSatisfy(change ->
                assertThatThrownBy(change).isInstanceOf(InvalidSetlistException.class).hasMessageContaining("cerrado"));
    }

    @Test
    void admiteHasta60Canciones() {
        for (int i = 0; i < 60; i++) propose("Canción " + i);
        assertThatThrownBy(() -> propose("Una más")).isInstanceOf(InvalidSetlistException.class).hasMessageContaining("60");
    }

    @Test
    void elTituloSeLimpiaYTieneLimites() {
        assertThat(new SongTitle(" Mourn ", " Una ")).isEqualTo(new SongTitle("Mourn", "Una"));
        List<ThrowingCallable> invalid = List.of(() -> new SongTitle(" ", "Una"), () -> new SongTitle("Mourn", null),
                () -> new SongTitle("a".repeat(121), "Una"), () -> new SongTitle("Mourn", "a".repeat(161)));
        assertThat(invalid).allSatisfy(title -> assertThatThrownBy(title).isInstanceOf(InvalidSetlistException.class));
    }
}
