package com.gresk.shared.infrastructure.persistence;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class ChildRowsTest {

    private record Row(int id, StringBuilder text) {}

    @Test
    void actualizaEnSuSitio_anade_quitaYOrdena() {
        Row one = new Row(1, new StringBuilder("a"));
        Row two = new Row(2, new StringBuilder("b"));
        List<Row> current = new ArrayList<>(List.of(one, two));
        List<Row> adopted = new ArrayList<>();
        Row three = new Row(3, new StringBuilder("c"));

        ChildRows.replace(current, List.of(three, new Row(1, new StringBuilder("z"))), Row::id,
                (row, changed) -> row.text().replace(0, row.text().length(), changed.text().toString()), row -> {
                    adopted.add(row);
                    return row;
                });

        assertThat(current).containsExactly(three, one);
        assertThat(one.text()).hasToString("z");
        assertThat(adopted).containsExactly(three);
    }

    @Test
    void valores_soloSeTocanSiCambian() {
        List<String> list = new ArrayList<>(List.of("a", "b"));
        ChildRows.replaceValues(list, List.of("b", "a"));
        assertThat(list).containsExactly("b", "a");
        List<String> untouched = Collections.unmodifiableList(new ArrayList<>(List.of("a")));
        assertThatCode(() -> ChildRows.replaceValues(untouched, List.of("a"))).doesNotThrowAnyException();

        Set<String> set = new HashSet<>(Set.of("a", "b"));
        ChildRows.replaceValues(set, Set.of("b", "c"));
        assertThat(set).containsExactlyInAnyOrder("b", "c");
    }
}
