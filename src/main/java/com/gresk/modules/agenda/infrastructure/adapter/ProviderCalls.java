package com.gresk.modules.agenda.infrastructure.adapter;

import com.gresk.modules.agenda.domain.exception.CalendarAuthorizationLostException;
import com.gresk.modules.agenda.domain.exception.CalendarProviderFailedException;
import com.gresk.modules.agenda.domain.model.valueobject.CalendarProvider;
import feign.FeignException;
import feign.RetryableException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;

import java.util.function.Supplier;

/**
 * Convierte los errores de HTTP en los del dominio. No guarda la excepción original: su mensaje lleva la dirección y el cuerpo de la
 * respuesta, y ahí puede haber tokens.
 */
public final class ProviderCalls {

    private static final int BAD_REQUEST = 400;
    private static final int UNAUTHORIZED = 401;

    private ProviderCalls() {}

    public static <T> T call(CalendarProvider provider, Supplier<T> call) {
        try {
            return call.get();
        } catch (RetryableException e) {
            throw new CalendarProviderFailedException(provider, "no contesta");
        } catch (FeignException e) {
            if (hasLostAuthorization(e)) throw new CalendarAuthorizationLostException(provider);
            throw new CalendarProviderFailedException(provider, "ha respondido " + e.status());
        } catch (CallNotPermittedException e) {
            throw new CalendarProviderFailedException(provider, "lleva un rato fallando y no se le llama");
        }
    }

    public static void run(CalendarProvider provider, Runnable call) {
        call(provider, () -> {
            call.run();
            return null;
        });
    }

    /** Un 401 de la API, o el {@code invalid_grant} con que OAuth2 dice que el permiso ya no vale. */
    private static boolean hasLostAuthorization(FeignException e) {
        return e.status() == UNAUTHORIZED || e.status() == BAD_REQUEST && e.contentUTF8().contains("invalid_grant");
    }
}
