package com.gresk.modules.curation.domain.model;

import com.gresk.modules.curation.domain.exception.DuplicateListItemException;
import com.gresk.modules.curation.domain.exception.InvalidCuratedListException;
import com.gresk.modules.curation.domain.exception.ListItemNotFoundException;
import com.gresk.shared.domain.id.UserId;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CuratedListTest {

    private static final UserId ANA = UserId.of(UUID.randomUUID());

    private final CuratedList list = CuratedList.create(ANA, " Mejores conciertos de jazz 2025 ", " ", null);

    @Test
    void naceVaciaYPrivada() {
        assertThat(list.getTitle()).isEqualTo("Mejores conciertos de jazz 2025");
        assertThat(list.getDescription()).isNull();
        assertThat(list.getVisibility()).isEqualTo(ListVisibility.PRIVATE);
        assertThat(list.isPublic()).isFalse();
        assertThat(list.getItems()).isEmpty();
        assertThat(list.belongsTo(ANA)).isTrue();
        assertThat(list.belongsTo(UserId.of(UUID.randomUUID()))).isFalse();
    }

    @Test
    void elTituloEsObligatorioYLosTextosTienenTope() {
        assertThatThrownBy(() -> list.rename("  ", null)).isInstanceOf(InvalidCuratedListException.class);
        assertThatThrownBy(() -> list.rename(null, null)).isInstanceOf(InvalidCuratedListException.class);
        assertThatThrownBy(() -> list.rename("a".repeat(121), null)).isInstanceOf(InvalidCuratedListException.class);
        assertThatThrownBy(() -> list.rename("Jazz", "a".repeat(501))).isInstanceOf(InvalidCuratedListException.class);

        list.rename("a".repeat(120), "a".repeat(500));
        assertThat(list.getDescription()).hasSize(500);
    }

    @Test
    void losElementosVanAlFinalYNoSeRepiten() {
        UUID entry = UUID.randomUUID();
        assertThat(list.addItem(ListedEntryType.JOURNAL_ENTRY, entry).position()).isZero();
        assertThat(list.addItem(ListedEntryType.VERIFIED_REVIEW, entry).position()).isEqualTo(1);

        assertThatThrownBy(() -> list.addItem(ListedEntryType.JOURNAL_ENTRY, entry)).isInstanceOf(DuplicateListItemException.class);
    }

    @Test
    void admiteHastaDoscientosElementos() {
        for (int i = 0; i < 200; i++) add();
        assertThatThrownBy(this::add).isInstanceOf(InvalidCuratedListException.class);
    }

    @Test
    void alQuitarUnoLosSiguientesSuben() {
        CuratedListItemId first = add();
        CuratedListItemId second = add();
        CuratedListItemId third = add();

        list.removeItem(first);

        assertThat(list.getItems()).extracting(CuratedListItem::id).containsExactly(second, third);
        assertThat(list.getItems()).extracting(CuratedListItem::position).containsExactly(0, 1);
        assertThatThrownBy(() -> list.removeItem(first)).isInstanceOf(ListItemNotFoundException.class);
    }

    @Test
    void ordenarPideTodosLosElementosUnaVez() {
        CuratedListItemId first = add();
        CuratedListItemId second = add();

        list.reorder(List.of(second, first));

        assertThat(list.getItems()).extracting(CuratedListItem::id).containsExactly(second, first);
        assertThat(list.getItems()).extracting(CuratedListItem::position).containsExactly(0, 1);
        assertThatThrownBy(() -> list.reorder(List.of(first))).isInstanceOf(InvalidCuratedListException.class);
        assertThatThrownBy(() -> list.reorder(List.of(first, first))).isInstanceOf(InvalidCuratedListException.class);
        assertThatThrownBy(() -> list.reorder(List.of(first, CuratedListItemId.generate()))).isInstanceOf(InvalidCuratedListException.class);
    }

    @Test
    void unaPosicionNuncaEsNegativa() {
        CuratedListItemId id = CuratedListItemId.generate();
        assertThatThrownBy(() -> new CuratedListItem(id, ListedEntryType.JOURNAL_ENTRY, UUID.randomUUID(), -1, Instant.now()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private CuratedListItemId add() {
        return list.addItem(ListedEntryType.JOURNAL_ENTRY, UUID.randomUUID()).id();
    }
}
