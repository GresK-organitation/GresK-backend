package com.gresk.modules.agenda.domain.port.out;

import com.gresk.modules.agenda.domain.exception.CalendarAuthorizationLostException;
import com.gresk.modules.agenda.domain.exception.CalendarProviderFailedException;
import com.gresk.modules.agenda.domain.model.AgendaEntry;
import com.gresk.modules.agenda.domain.model.valueobject.CalendarProvider;
import com.gresk.modules.agenda.domain.model.valueobject.ExternalChanges;
import com.gresk.modules.agenda.domain.model.valueobject.OAuthTokenRef;
import com.gresk.modules.agenda.domain.model.valueobject.WatchChannel;

/**
 * Un proveedor de calendario: su conexión OAuth y sus eventos. Hay un adaptador por proveedor. Todo lo que llama fuera lanza
 * {@link CalendarProviderFailedException} si el proveedor falla y {@link CalendarAuthorizationLostException} si ya no acepta el permiso.
 */
public interface ExternalCalendarPort {

    CalendarProvider provider();

    /** Si este entorno tiene las credenciales del proveedor. */
    boolean isConfigured();

    /** Dónde da permiso la promotora. {@code state} vuelve tal cual en el callback. */
    String authorizationUrl(String state);

    Connection connect(String authorizationCode);

    OAuthTokenRef refresh(OAuthTokenRef tokens);

    /** Retira el permiso en el proveedor, si este lo permite. */
    void revoke(OAuthTokenRef tokens);

    /** @param syncToken {@code null} para traer todo lo que queda por venir */
    ExternalChanges pull(OAuthTokenRef tokens, String syncToken);

    /** Crea el evento de una entrada. Repetirlo con la misma entrada no crea otro. */
    PushedEvent push(OAuthTokenRef tokens, AgendaEntry entry);

    /** Si este entorno tiene una dirección pública en la que recibir avisos. */
    boolean canWatch();

    WatchChannel watch(OAuthTokenRef tokens, String clientStateSecret);

    void stopWatching(OAuthTokenRef tokens, WatchChannel channel);

    /** @param accountEmail {@code null} si el proveedor no lo ha querido decir */
    record Connection(OAuthTokenRef tokens, String accountEmail) {}

    /** @param version {@code null} si no la ha devuelto */
    record PushedEvent(String id, String version) {}
}
