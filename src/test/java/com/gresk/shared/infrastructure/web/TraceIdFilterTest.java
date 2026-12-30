package com.gresk.shared.infrastructure.web;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TraceIdFilterTest {

    private final TraceIdFilter filter = new TraceIdFilter();

    @Test
    void la_peticion_lleva_el_mismo_traceId_en_el_mdc_y_en_la_cabecera() throws Exception {
        var response = new MockHttpServletResponse();
        var inside = new AtomicReference<String>();

        filter.doFilter(new MockHttpServletRequest(), response, (req, res) -> inside.set(TraceId.current()));

        assertThat(inside.get()).matches("[0-9a-f]{32}");
        assertThat(response.getHeader(TraceId.HEADER)).isEqualTo(inside.get());
        assertThat(TraceId.current()).isNull();
    }

    @Test
    void el_traceId_que_manda_el_cliente_se_ignora() throws Exception {
        var request = new MockHttpServletRequest();
        request.addHeader(TraceId.HEADER, "falso");
        var response = new MockHttpServletResponse();

        filter.doFilter(request, response, (req, res) -> {});

        assertThat(response.getHeader(TraceId.HEADER)).isNotEqualTo("falso");
    }

    @Test
    void el_mdc_se_limpia_aunque_la_peticion_falle() {
        assertThatThrownBy(() -> filter.doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(),
                (req, res) -> { throw new IllegalStateException("fallo"); }))
                .isInstanceOf(IllegalStateException.class);

        assertThat(TraceId.current()).isNull();
    }
}
