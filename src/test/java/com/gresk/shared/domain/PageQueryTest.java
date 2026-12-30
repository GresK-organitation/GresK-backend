package com.gresk.shared.domain;

import com.gresk.shared.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PageQueryTest {

    @Test
    void recortaLoQuePideUnClienteAlMaximoGlobal() {
        assertThat(PageQuery.of(2, 5000)).isEqualTo(new PageQuery(2, 100));
        assertThat(PageQuery.of(0, 20).size()).isEqualTo(20);
        assertThat(PageQuery.limit(5000)).isEqualTo(100);
        assertThat(PageQuery.limit(-3)).isEqualTo(1);
    }

    @Test
    void lasConsultasInternasPuedenPedirMas() {
        assertThat(PageQuery.first(500)).isEqualTo(new PageQuery(0, 500));
    }

    @Test
    void rechazaPaginasImposibles() {
        assertThatThrownBy(() -> PageQuery.of(-1, 20)).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> PageQuery.of(0, 0)).isInstanceOf(ValidationException.class);
    }

    @Test
    void elDesplazamientoNoDesborda() {
        assertThat(new PageQuery(Integer.MAX_VALUE, 100).offset()).isEqualTo(Integer.MAX_VALUE * 100L);
    }

    @Test
    void mapConservaPaginaYTotal() {
        PageResult<String> r = new PageResult<>(List.of(1, 2), PageQuery.of(1, 2), 7).map(String::valueOf);
        assertThat(r).isEqualTo(new PageResult<>(List.of("1", "2"), PageQuery.of(1, 2), 7));
    }
}
