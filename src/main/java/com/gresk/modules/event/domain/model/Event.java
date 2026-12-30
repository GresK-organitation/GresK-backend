package com.gresk.modules.event.domain.model;

import com.gresk.modules.event.domain.exception.EventAlreadyStartedException;
import com.gresk.modules.event.domain.exception.EventDoorsClosedException;
import com.gresk.modules.event.domain.exception.EventNotOnSaleException;
import com.gresk.modules.event.domain.exception.EventSoldOutException;
import com.gresk.modules.event.domain.exception.IncompleteEventException;
import com.gresk.modules.event.domain.exception.InvalidEventTransitionException;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.exception.ValidationException;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.AssetId;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Un concierto a la venta o en preparación: su ficha, su aforo, su precio y las medias de sus valoraciones. */
public final class Event {

    /** Cuánto antes del concierto se empiezan a validar entradas en la puerta. */
    public static final Duration DOORS_OPEN_BEFORE = Duration.ofHours(6);
    /** El IVA de la entrada de un concierto, en %. */
    public static final BigDecimal DEFAULT_TICKET_VAT_RATE = new BigDecimal("10.00");
    /** Pasado este tiempo desde que empieza, el concierto se da por terminado. */
    public static final Duration MAX_LENGTH = Duration.ofHours(8);

    private final EventId    id;
    private final PromoterId promoterId;
    private final Instant    createdAt;

    private String           title;
    private String           description;       // null mientras no se rellene la ficha de venta
    private EventStatus      status;
    private Set<MusicGenre>  genres;
    private Price            price;
    private BigDecimal       ticketVatRate;     // en %; el precio ya lo lleva dentro
    private Price            discountedPrice;   // null si ahora mismo se vende al precio original
    private FlashDeal        flashDeal;         // null si no hay rebaja, ni activa ni preparada
    private Capacity         capacity;
    private Instant          eventDate;
    private VenueSnapshot    venue;
    private Instant          revealAt;
    private AssetId          coverImage;
    private List<UUID>       artistIds;         // en el orden del cartel, cabeza primero
    private EventRatingStats ratingStats;

    private Event(EventId id, PromoterId promoterId, Instant createdAt, String title, String description, EventStatus status,
                  Set<MusicGenre> genres, Price price, BigDecimal ticketVatRate, Price discountedPrice, FlashDeal flashDeal,
                  Capacity capacity, Instant eventDate, VenueSnapshot venue, Instant revealAt, AssetId coverImage, List<UUID> artistIds,
                  EventRatingStats ratingStats) {
        this.id              = id;
        this.promoterId      = promoterId;
        this.createdAt       = createdAt;
        this.title           = title;
        this.description     = description;
        this.status          = status;
        this.genres          = Set.copyOf(genres);
        this.price           = price;
        this.ticketVatRate   = ticketVatRate;
        this.discountedPrice = discountedPrice;
        this.flashDeal       = flashDeal;
        this.capacity        = capacity;
        this.eventDate       = eventDate;
        this.venue           = venue;
        this.revealAt        = revealAt;
        this.coverImage      = coverImage;
        this.artistIds       = List.copyOf(artistIds);
        this.ratingStats     = ratingStats;
    }

    /** Un borrador con solo el título; el resto de la ficha se va rellenando. */
    public static Event create(String title, PromoterId promoterId) {
        return new Event(EventId.generate(), promoterId, Instant.now(), requireTitle(title), null, EventStatus.DRAFT, Set.of(),
                null, DEFAULT_TICKET_VAT_RATE, null, null, null, null, null, null, null, List.of(), EventRatingStats.empty());
    }

    /** Un evento ya guardado. */
    public static Event reconstitute(EventId id, PromoterId promoterId, Instant createdAt, String title, String description,
                                     EventStatus status, Set<MusicGenre> genres, Price price, BigDecimal ticketVatRate,
                                     Price discountedPrice, FlashDeal flashDeal, Capacity capacity, Instant eventDate, VenueSnapshot venue,
                                     Instant revealAt, AssetId coverImage, List<UUID> artistIds, EventRatingStats ratingStats) {
        return new Event(id, promoterId, createdAt, title, description, status, genres, price, ticketVatRate, discountedPrice,
                flashDeal, capacity, eventDate, venue, revealAt, coverImage, artistIds, ratingStats);
    }

    // ── Estados ──────────────────────────────────────────────────────────────

    /** Abre la venta de un borrador con género, precio, aforo y fecha. */
    public void publish() {
        // Agotado -> publicado también es una transición válida, pero la dan las plazas libres, no quien publica.
        if (status != EventStatus.DRAFT) throw new InvalidEventTransitionException("No se puede publicar un evento en estado " + status);
        requireForPublishing(!genres.isEmpty(), "el género");
        requireForPublishing(price != null, "el precio");
        requireForPublishing(capacity != null, "el aforo");
        requireForPublishing(eventDate != null, "la fecha");
        status = EventStatus.PUBLISHED;
    }

    public void finish() {
        transitionTo(EventStatus.FINISHED, "terminar");
    }

    /** Lo termina si estaba a la venta y ya ha pasado {@link #MAX_LENGTH}. Devuelve si lo ha terminado. */
    public boolean finishIfOver(Instant now) {
        boolean announced = status == EventStatus.PUBLISHED || status == EventStatus.SOLD_OUT;
        if (!announced || eventDate == null || eventDate.plus(MAX_LENGTH).isAfter(now)) return false;
        endDiscount();
        finish();
        return true;
    }

    public void cancel() {
        transitionTo(EventStatus.CANCELLED, "cancelar");
    }

    /** Un evento terminado o cancelado ya no se edita. */
    public void assertEditable() {
        if (isClosed()) throw new InvalidEventTransitionException("No se puede editar un evento en estado " + status);
    }

    private boolean isClosed() {
        return status == EventStatus.FINISHED || status == EventStatus.CANCELLED;
    }

    private void transitionTo(EventStatus target, String action) {
        if (!status.canTransitionTo(target)) {
            throw new InvalidEventTransitionException("No se puede " + action + " un evento en estado " + status);
        }
        status = target;
    }

    private static void requireForPublishing(boolean present, String field) {
        if (!present) throw new IncompleteEventException("Para publicar el evento falta " + field);
    }

    // ── Venta ────────────────────────────────────────────────────────────────

    /** Solo se venden entradas de conciertos publicados, que no han empezado y con plazas libres. */
    public void assertCanSellTickets(Instant now) {
        switch (status) {
            case DRAFT -> throw new EventNotOnSaleException("Las entradas de este concierto aún no están a la venta.");
            case CANCELLED -> throw new EventNotOnSaleException("Este concierto está cancelado.");
            case FINISHED -> throw new EventNotOnSaleException("Este concierto ya ha terminado.");
            case PUBLISHED, SOLD_OUT -> { }
        }
        if (eventDate == null || !eventDate.isAfter(now)) {
            throw new EventAlreadyStartedException();
        }
        if (status == EventStatus.SOLD_OUT || !hasFreeSeats()) {
            throw new EventSoldOutException();
        }
    }

    /** Las entradas pasan en la puerta desde {@link #DOORS_OPEN_BEFORE} hasta que el concierto se da por terminado. */
    public void assertDoorsOpen(Instant now) {
        if (status == EventStatus.CANCELLED) throw new EventDoorsClosedException("Este concierto está cancelado.");
        if (eventDate == null) return;
        if (now.isBefore(eventDate.minus(DOORS_OPEN_BEFORE))) {
            throw new EventDoorsClosedException("Todavía no se puede entrar: las entradas pasan desde 6 horas antes del concierto.");
        }
        if (now.isAfter(eventDate.plus(MAX_LENGTH))) {
            throw new EventDoorsClosedException("Este concierto ya ha terminado.");
        }
    }

    /** Lo que cuesta la entrada ahora mismo, con la rebaja si está activa. */
    public Price effectivePrice() {
        return discountedPrice != null ? discountedPrice : price;
    }

    /**
     * Cambia el aforo sin perder las entradas vendidas. Si quedan plazas libres, un evento agotado vuelve a la venta; si no
     * queda ninguna, uno publicado pasa a agotado.
     */
    public void changeTotalCapacity(int total) {
        capacity = capacity == null ? Capacity.of(total) : capacity.resizedTo(total);
        if (status == EventStatus.SOLD_OUT && hasFreeSeats()) status = EventStatus.PUBLISHED;
        else if (status == EventStatus.PUBLISHED && !hasFreeSeats()) status = EventStatus.SOLD_OUT;
    }

    private boolean hasFreeSeats() {
        return capacity != null && capacity.available() > 0;
    }

    // ── Rebaja ───────────────────────────────────────────────────────────────

    /**
     * Fija un precio rebajado. Sustituye a la rebaja anterior y se activa en el acto si procede; si no, la activan la
     * publicación o el job de rebajas.
     *
     * @param amount            precio exacto: mayor que 0 y menor que el original
     * @param startsHoursBefore horas antes del evento en que empieza; {@code null} = ya, o al abrir la venta
     * @param durationHours     cuánto dura una vez activa; {@code null} = hasta que se quite
     */
    public void setDiscount(BigDecimal amount, Integer startsHoursBefore, Integer durationHours, Instant now) {
        if (isClosed()) {
            throw new InvalidEventTransitionException("El evento ya ha terminado o está cancelado: no se puede cambiar el precio");
        }
        if (eventDate != null && !eventDate.isAfter(now)) {
            throw new InvalidEventTransitionException("El evento ya ha empezado: no se puede cambiar el precio");
        }
        if (price == null) {
            throw new IncompleteEventException("Pon primero el precio de la entrada en la ficha");
        }
        scheduleDiscount(FlashDeal.toPrice(amount, price, startsHoursBefore, durationHours));
        applyDiscountIfDue(now);
    }

    /** Prepara una rebaja en porcentaje para las últimas horas antes del evento. Sustituye a la anterior. */
    public void scheduleDiscount(FlashDeal deal) {
        endDiscount();
        flashDeal = deal;
    }

    /** Quita la rebaja, activa o preparada, y vuelve al precio original. */
    public void endDiscount() {
        flashDeal = null;
        discountedPrice = null;
    }

    /** Activa la rebaja si ya le toca. Solo con la venta abierta: en borrador espera a que se publique. */
    public boolean applyDiscountIfDue(Instant now) {
        boolean onSale = status == EventStatus.PUBLISHED && hasFreeSeats() && eventDate != null && eventDate.isAfter(now);
        if (flashDeal == null || !onSale || !flashDeal.isDue(eventDate, now)) return false;
        flashDeal = flashDeal.appliedAt(now);
        discountedPrice = flashDeal.priceOff(price);
        return true;
    }

    /** Termina la rebaja si se ha cumplido su duración. Devuelve si la ha terminado. */
    public boolean endDiscountIfExpired(Instant now) {
        if (flashDeal == null || !flashDeal.isExpired(now)) return false;
        endDiscount();
        return true;
    }

    // ── Ficha ────────────────────────────────────────────────────────────────

    public void rename(String title) {
        this.title = requireTitle(title);
    }

    public void describe(String description) {
        this.description = description;
    }

    public void changeGenres(Set<MusicGenre> genres) {
        this.genres = Set.copyOf(genres);
    }

    /** Cambia el precio original y recalcula la rebaja; si el nuevo ya es igual o más barato que la rebaja, la quita. */
    public void changePrice(Price price) {
        this.price = price;
        if (flashDeal == null) return;
        if (!flashDeal.isCheaperThan(price)) {
            endDiscount();
            return;
        }
        flashDeal = flashDeal.repricedFor(price);
        if (flashDeal.applied()) discountedPrice = flashDeal.priceOff(price);
    }

    /**
     * Cambia el IVA que lleva dentro el precio de la entrada. También con el concierto terminado: solo afecta a las cuentas de la
     * promotora, nunca a lo que se cobra.
     *
     * @param rate de 0 a 100, con dos decimales como mucho
     */
    public void changeTicketVatRate(BigDecimal rate) {
        if (rate == null || rate.signum() < 0 || rate.compareTo(BigDecimal.valueOf(100)) > 0 || rate.stripTrailingZeros().scale() > 2) {
            throw new ValidationException("INVALID_TICKET_VAT_RATE", "El IVA de la entrada tiene que estar entre 0 y 100.");
        }
        ticketVatRate = rate.setScale(2, RoundingMode.UNNECESSARY);
    }

    public void reschedule(Instant eventDate) {
        this.eventDate = eventDate;
    }

    public void moveTo(VenueSnapshot venue) {
        this.venue = venue;
    }

    public void revealAt(Instant revealAt) {
        this.revealAt = revealAt;
    }

    public void changeCover(AssetId coverImage) {
        this.coverImage = coverImage;
    }

    /** @param artistIds en el orden del cartel, cabeza primero */
    public void changeLineup(List<UUID> artistIds) {
        this.artistIds = List.copyOf(artistIds);
    }

    private static String requireTitle(String title) {
        if (title == null || title.isBlank()) throw new ValidationException("INVALID_EVENT_TITLE", "El evento necesita un título.");
        return title;
    }

    // ── Valoraciones ─────────────────────────────────────────────────────────

    public void addRating(EventScores scores) {
        ratingStats = ratingStats.plus(scores);
    }

    /** Alguien ha corregido su valoración. */
    public void changeRating(EventScores before, EventScores after) {
        ratingStats = ratingStats.replacing(before, after);
    }

    // ── Datos ────────────────────────────────────────────────────────────────

    public EventId          getId()              { return id; }
    public PromoterId       getPromoterId()      { return promoterId; }
    public Instant          getCreatedAt()       { return createdAt; }
    public String           getTitle()           { return title; }
    public String           getDescription()     { return description; }
    public EventStatus      getStatus()          { return status; }
    public Set<MusicGenre>  getGenres()          { return genres; }
    public Price            getPrice()           { return price; }
    public BigDecimal       getTicketVatRate()   { return ticketVatRate; }
    public Price            getDiscountedPrice() { return discountedPrice; }
    public FlashDeal        getFlashDeal()       { return flashDeal; }
    public Capacity         getCapacity()        { return capacity; }
    public Instant          getEventDate()       { return eventDate; }
    public VenueSnapshot    getVenue()           { return venue; }
    public Instant          getRevealAt()        { return revealAt; }
    public AssetId          getCoverImage()      { return coverImage; }
    public List<UUID>       getArtistIds()       { return artistIds; }
    public EventRatingStats getRatingStats()     { return ratingStats; }
}
