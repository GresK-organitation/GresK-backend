package com.gresk.shared.infrastructure.observability;

import com.gresk.shared.infrastructure.logging.SensitiveData;
import io.sentry.Breadcrumb;
import io.sentry.Hint;
import io.sentry.SentryEvent;
import io.sentry.SentryOptions;
import io.sentry.protocol.Message;
import io.sentry.protocol.Request;
import io.sentry.protocol.SentryException;

import java.util.ArrayList;
import java.util.List;

/**
 * Quita de un error lo que no debe salir hacia Sentry. De la petición solo quedan el método y la dirección, sin parámetros: ni cabeceras, ni cookies,
 * ni cuerpo. En los textos tapa lo mismo que en el log. De la persona no se manda nada, salvo su seudónimo, como etiqueta.
 */
class SentryScrubber implements SentryOptions.BeforeSendCallback {

    @Override
    public SentryEvent execute(SentryEvent event, Hint hint) {
        event.setUser(null);
        event.setServerName(null);
        if (event.getRequest() != null) event.setRequest(onlyAddress(event.getRequest()));
        if (event.getMessage() != null) mask(event.getMessage());
        if (event.getExceptions() != null) {
            for (SentryException exception : event.getExceptions()) exception.setValue(SensitiveData.mask(exception.getValue()));
        }
        if (event.getBreadcrumbs() != null) {
            event.setBreadcrumbs(new ArrayList<>(event.getBreadcrumbs().stream().map(SentryScrubber::onlyText).toList()));
        }
        return event;
    }

    private static Request onlyAddress(Request original) {
        Request request = new Request();
        request.setMethod(original.getMethod());
        request.setUrl(SensitiveData.mask(original.getUrl()));
        return request;
    }

    private static void mask(Message message) {
        message.setFormatted(SensitiveData.mask(message.getFormatted()));
        message.setMessage(SensitiveData.mask(message.getMessage()));
        List<String> params = message.getParams();
        if (params != null) message.setParams(params.stream().map(SensitiveData::mask).toList());
    }

    private static Breadcrumb onlyText(Breadcrumb original) {
        Breadcrumb breadcrumb = new Breadcrumb(original.getTimestamp());
        breadcrumb.setCategory(original.getCategory());
        breadcrumb.setLevel(original.getLevel());
        breadcrumb.setMessage(SensitiveData.mask(original.getMessage()));
        return breadcrumb;
    }
}
