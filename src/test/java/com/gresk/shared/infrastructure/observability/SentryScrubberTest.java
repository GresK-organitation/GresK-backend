package com.gresk.shared.infrastructure.observability;

import io.sentry.Breadcrumb;
import io.sentry.Hint;
import io.sentry.SentryEvent;
import io.sentry.protocol.Message;
import io.sentry.protocol.Request;
import io.sentry.protocol.SentryException;
import io.sentry.protocol.User;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class SentryScrubberTest {

    private final SentryScrubber scrubber = new SentryScrubber();

    @Test
    void noSaleNadaDeLaPersonaNiDeSuPeticion() {
        SentryEvent event = new SentryEvent();
        User user = new User();
        user.setEmail("laura@example.com");
        event.setUser(user);
        event.setServerName("servidor");
        Request request = new Request();
        request.setMethod("GET");
        request.setUrl("https://api.gresk.es/api/v1/contracts/public/Zx81aaaaBBBBcccc");
        request.setQueryString("code=secreto");
        request.setCookies("gresk_refresh=secreto");
        request.setHeaders(Map.of("Authorization", "Bearer secreto"));
        request.setData("{\"password\":\"secreto\"}");
        event.setRequest(request);

        SentryEvent sent = scrubber.execute(event, new Hint());

        assertThat(sent.getUser()).isNull();
        assertThat(sent.getServerName()).isNull();
        assertThat(sent.getRequest().getMethod()).isEqualTo("GET");
        assertThat(sent.getRequest().getUrl()).isEqualTo("https://api.gresk.es/api/v1/contracts/public/***");
        assertThat(sent.getRequest()).extracting(Request::getQueryString, Request::getCookies, Request::getHeaders, Request::getData)
                .containsOnlyNulls();
    }

    @Test
    void tapaLosTextos() {
        SentryEvent event = new SentryEvent();
        Message message = new Message();
        message.setMessage("Aviso para {}");
        message.setFormatted("Aviso para laura@example.com");
        message.setParams(List.of("laura@example.com"));
        event.setMessage(message);
        SentryException exception = new SentryException();
        exception.setValue("550 laura@example.com no existe");
        event.setExceptions(List.of(exception));
        Breadcrumb breadcrumb = new Breadcrumb("Enviado a laura@example.com");
        breadcrumb.setData("url", "https://otro.example/?email=laura@example.com");
        event.setBreadcrumbs(List.of(breadcrumb));

        SentryEvent sent = scrubber.execute(event, new Hint());

        assertThat(sent.getMessage().getFormatted()).isEqualTo("Aviso para l***@example.com");
        assertThat(sent.getMessage().getParams()).containsExactly("l***@example.com");
        assertThat(sent.getExceptions().getFirst().getValue()).isEqualTo("550 l***@example.com no existe");
        assertThat(sent.getBreadcrumbs().getFirst().getMessage()).isEqualTo("Enviado a l***@example.com");
        assertThat(sent.getBreadcrumbs().getFirst().getData()).isEmpty();
    }

    @Test
    void unEventoVacioNoFalla() {
        assertThat(scrubber.execute(new SentryEvent(), new Hint())).isNotNull();
    }
}
