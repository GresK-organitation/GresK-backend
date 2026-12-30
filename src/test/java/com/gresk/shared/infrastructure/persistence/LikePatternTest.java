package com.gresk.shared.infrastructure.persistence;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LikePatternTest {

    @Test
    void loQueEscribeElUsuarioNoFuncionaComoComodin() {
        assertThat(LikePattern.contains("apolo")).isEqualTo("%apolo%");
        assertThat(LikePattern.contains("100%_¡ya!")).isEqualTo("%100!%!_¡ya!!%");
    }
}
