package com.gresk.modules.event.domain.port.out;

import com.gresk.modules.event.domain.model.Event;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Eventos guardados. */
public interface EventRepository {

    Event save(Event event);

    Optional<Event> findById(EventId id);

    /** Los que existan de esos, sin un orden concreto. */
    List<Event> findAllById(Collection<EventId> ids);

    /**
     * Igual que {@link #findById}, pero bloquea la fila hasta el final de la transacción. Es obligatorio para leer, cambiar y
     * guardar: {@link #save} escribe el evento entero, así que sin bloqueo una compra simultánea desharía un cambio de precio, y
     * al revés.
     */
    Optional<Event> findByIdForUpdate(EventId id);

    /**
     * Ocupa plazas de forma atómica en la base de datos, sin leer antes el aforo: dos compras simultáneas de la última plaza no
     * pueden conseguirla las dos. Al ocupar la última, el evento pasa a {@code SOLD_OUT}.
     *
     * @return {@code false} si no quedan plazas suficientes o el evento ya no está publicado
     */
    boolean tryReserveSeats(EventId id, int seats);

    /** Devuelve plazas ocupadas; un evento {@code SOLD_OUT} vuelve a {@code PUBLISHED}. */
    void releaseSeats(EventId id, int seats);

    boolean existsById(EventId id);

    /** Si el evento existe y es de esa promotora. */
    boolean existsByIdAndPromoter(EventId id, PromoterId promoterId);

    /** Del más antiguo al más lejano. */
    PageResult<Event> search(EventFilter filter, PageQuery page);

    /** Los más recientes primero. */
    List<Event> findLatest(EventFilter filter, int limit);

    /** Publicados, con plazas libres y que empiezan entre las dos fechas, por orden de inicio. */
    PageResult<Event> findOnSaleBetween(Instant from, Instant to, PageQuery page);

    /** Publicados, futuros y con alguno de esos géneros, del más cercano al más lejano. {@code city} exacta o {@code null}. */
    List<Event> findUpcoming(String city, Set<MusicGenre> genres, Instant now, int limit);

    /** De esos artistas, los que tocan en eventos publicados de esa ciudad entre las dos fechas. */
    Set<UUID> findArtistsPlaying(Collection<UUID> artistIds, String city, Instant from, Instant to);

    /** Los de la promotora en ese rango, en cualquier estado y por fecha. {@code to} excluida. */
    List<Event> findByPromoter(PromoterId promoterId, Instant from, Instant to);

    /** Publicados o agotados que empiezan en ese rango, por fecha. {@code to} excluida. */
    List<Event> findAnnounced(Instant from, Instant to);

    /** Los que tienen una rebaja preparada a la que ya le toca activarse. */
    List<EventId> findWithDiscountDue(Instant now);

    /** Los que tienen una rebaja activa que ya ha cumplido su duración. */
    List<EventId> findWithDiscountExpired(Instant now);

    /** Los que siguen a la venta o agotados y empezaron en {@code limit} o antes. */
    List<EventId> findStartedBefore(Instant limit);
}
