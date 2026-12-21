package com.gresk.modules.event.domain.model;

import com.gresk.modules.event.domain.exception.EventNotPublishedException;
import com.gresk.modules.event.domain.exception.EventSoldOutException;
import com.gresk.modules.event.domain.exception.IncompleteEventException;
import com.gresk.modules.event.domain.exception.InvalidEventTransitionException;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.valueobject.AssetId;
import com.gresk.shared.domain.valueobject.Percentage;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class Event {

    /** Margen tras la hora de inicio en el que el concierto sigue en marcha (igual que en la app). */
    public static final Duration RUNNING_TIME = Duration.ofHours(8);

    private final EventId      id;
    private final PromoterId   promoterId;
    private final Instant      createdAt;

    private Long              version;           // bloqueo optimista; null hasta que se guarda por primera vez
    private String            title;
    private String            description;       // null mientras no se rellene la ficha de venta
    private EventStatus      status;
    private Set<MusicGenre>  genres;
    private Price            price;
    private Price            discountedPrice;   // null mientras no se aplique descuento
    private Capacity         capacity;
    private Instant          eventDate;
    private VenueSnapshot    venueSnapshot;
    private Instant          revealAt;
    private AssetId          coverImage;
    private List<UUID>       artistIds;         // FKs al agregado Artist; orden = orden de cartel (cabeza primero)
    private EventRatingStats ratingStats;

    // ── Flash Deal ───────────────────────────────────────────────────────────
    private boolean flashDealEnabled;
    private Integer flashDealHoursThreshold;   // null si no configurado
    private Integer flashDealDiscountPercent;  // 1–99
    private boolean flashDealApplied;          // true mientras la rebaja está activa
    private BigDecimal flashDealPrice;         // precio exacto rebajado; null = calcular con el porcentaje
    private Integer flashDealDurationHours;    // null = hasta que la promotora lo quite
    private Instant flashDealEndsAt;           // se calcula al activarse

    private Event(EventId id, String title, PromoterId promoterId,
                  Set<MusicGenre> genres, Price price, Price discountedPrice,
                  Capacity capacity, Instant eventDate,
                  VenueSnapshot venueSnapshot, Instant revealAt,
                  AssetId coverImage, List<UUID> artistIds,
                  EventStatus status, Instant createdAt,
                  EventRatingStats ratingStats,
                  boolean flashDealEnabled, Integer flashDealHoursThreshold,
                  Integer flashDealDiscountPercent, boolean flashDealApplied,
                  String description, BigDecimal flashDealPrice,
                  Integer flashDealDurationHours, Instant flashDealEndsAt) {
        this.id                       = id;
        this.title                    = title;
        this.description              = description;
        this.promoterId               = promoterId;
        this.genres                   = genres != null ? new java.util.HashSet<>(genres) : new java.util.HashSet<>();
        this.price                    = price;
        this.discountedPrice          = discountedPrice;
        this.capacity                 = capacity;
        this.eventDate                = eventDate;
        this.venueSnapshot            = venueSnapshot;
        this.revealAt                 = revealAt;
        this.coverImage               = coverImage;
        this.artistIds                = artistIds != null ? new java.util.ArrayList<>(artistIds) : new java.util.ArrayList<>();
        this.status                   = status;
        this.createdAt                = createdAt;
        this.ratingStats              = ratingStats != null ? ratingStats : EventRatingStats.empty();
        this.flashDealEnabled         = flashDealEnabled;
        this.flashDealHoursThreshold  = flashDealHoursThreshold;
        this.flashDealDiscountPercent = flashDealDiscountPercent;
        this.flashDealApplied         = flashDealApplied;
        this.flashDealPrice           = flashDealPrice;
        this.flashDealDurationHours   = flashDealDurationHours;
        this.flashDealEndsAt          = flashDealEndsAt;
    }

    // ── Factorías ────────────────────────────────────────────────────────────

    public static Event create(String title, PromoterId promoterId) {
        return new Event(
                EventId.generate(), title, promoterId,
                null, null, null, null, null, null, null, null, null,
                EventStatus.DRAFT, Instant.now(), EventRatingStats.empty(),
                false, null, null, false, null, null, null, null
        );
    }

    /** Reconstitución completa incluyendo stats de valoración y flash deal. */
    public static Event reconstitute(EventId id, String title, PromoterId promoterId,
                                     Set<MusicGenre> genres, Price price, Price discountedPrice,
                                     Capacity capacity, Instant eventDate,
                                     VenueSnapshot venueSnapshot, Instant revealAt,
                                     AssetId coverImage, List<UUID> artistIds,
                                     EventStatus status, Instant createdAt,
                                     EventRatingStats ratingStats,
                                     boolean flashDealEnabled, Integer flashDealHoursThreshold,
                                     Integer flashDealDiscountPercent, boolean flashDealApplied,
                                     String description, BigDecimal flashDealPrice,
                                     Integer flashDealDurationHours, Instant flashDealEndsAt) {
        return new Event(id, title, promoterId, genres, price, discountedPrice,
                capacity, eventDate, venueSnapshot, revealAt,
                coverImage, artistIds, status, createdAt, ratingStats,
                flashDealEnabled, flashDealHoursThreshold,
                flashDealDiscountPercent, flashDealApplied, description,
                flashDealPrice, flashDealDurationHours, flashDealEndsAt);
    }

    // ── Comportamientos ──────────────────────────────────────────────────────

    public void publish() {
        if (genres == null || genres.isEmpty()) {
            throw new IncompleteEventException("Cannot publish event: genre is missing");
        }
        if (price == null) {
            throw new IncompleteEventException("Cannot publish event: price is missing");
        }
        if (capacity == null) {
            throw new IncompleteEventException("Cannot publish event: capacity is missing");
        }
        if (eventDate == null) {
            throw new IncompleteEventException("Cannot publish event: eventDate is missing");
        }
        if (!status.canTransitionTo(EventStatus.PUBLISHED)) {
            throw new InvalidEventTransitionException(
                    "Cannot transition from " + status + " to PUBLISHED");
        }
        this.status = EventStatus.PUBLISHED;
    }

    public void finish() {
        if (!status.canTransitionTo(EventStatus.FINISHED)) {
            throw new InvalidEventTransitionException(
                    "Cannot transition from " + status + " to FINISHED");
        }
        this.status = EventStatus.FINISHED;
    }

    public void cancel() {
        if (!status.canTransitionTo(EventStatus.CANCELLED)) {
            throw new InvalidEventTransitionException(
                    "Cannot transition from " + status + " to CANCELLED");
        }
        this.status = EventStatus.CANCELLED;
    }

    public void rename(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Event title must not be blank");
        }
        this.title = title;
    }

    public void withDescription(String description) {
        this.description = description;
    }

    /**
     * Cambia el aforo total conservando las entradas ya vendidas: {@code available} se
     * recalcula como {@code newTotal - sold}, nunca se resetea a {@code newTotal} sin más
     * (eso borraría el conteo de ventas reales de un evento ya publicado).
     */
    public void updateTotalCapacity(int newTotal) {
        if (capacity == null) {
            this.capacity = Capacity.of(newTotal);
            return;
        }
        int sold = capacity.total() - capacity.available();
        if (newTotal < sold) {
            throw new IllegalArgumentException(
                    "New totalCapacity (" + newTotal + ") cannot be less than tickets already sold (" + sold + ")");
        }
        this.capacity = new Capacity(newTotal, newTotal - sold);
    }

    /** Terminado: la promotora lo cerró o ya pasó {@link #RUNNING_TIME} desde que empezó. */
    public boolean hasEnded(Instant now) {
        return status == EventStatus.FINISHED
                || (eventDate != null && eventDate.plus(RUNNING_TIME).isBefore(now));
    }

    /** Solo se venden entradas de conciertos publicados que no han terminado. */
    public void ensureOnSale(Instant now) {
        if (status == EventStatus.CANCELLED) {
            throw new EventNotPublishedException("Este concierto está cancelado.");
        }
        if (hasEnded(now)) {
            throw new EventNotPublishedException("Este concierto ya ha terminado.");
        }
        if (status == EventStatus.SOLD_OUT) {
            throw new EventSoldOutException(id.value().toString());
        }
        if (status != EventStatus.PUBLISHED) {
            throw new EventNotPublishedException("Las entradas de este concierto aún no están a la venta.");
        }
    }

    public void decrementCapacity() {
        if (capacity == null) {
            throw new IllegalStateException("Event has no capacity set");
        }
        this.capacity = capacity.reserve(1);
        if (this.capacity.available() == 0 && this.status == EventStatus.PUBLISHED) {
            this.status = EventStatus.SOLD_OUT;
        }
    }

    public void restoreCapacity() {
        if (capacity == null) {
            throw new IllegalStateException("Event has no capacity set");
        }
        this.capacity = new Capacity(capacity.total(), capacity.available() + 1);
        if (this.status == EventStatus.SOLD_OUT) {
            this.status = EventStatus.PUBLISHED;
        }
    }

    /**
     * Aplica un descuento al precio original de forma inmutable.
     * El precio original se conserva; discountedPrice refleja el precio con descuento.
     *
     * @param percent porcentaje entre 0 y 100
     */
    public void applyDiscount(Percentage percent) {
        if (price == null) {
            throw new IllegalStateException("Cannot apply discount: event has no price set");
        }
        BigDecimal reduction = price.amount().multiply(percent.asFraction());
        BigDecimal newAmount = price.amount().subtract(reduction).setScale(2, RoundingMode.HALF_UP);
        this.discountedPrice = new Price(newAmount, price.currency());
    }

    /**
     * Elimina el descuento activo, restaurando el precio original.
     * Llamado automáticamente al desactivar el flash deal.
     */
    public void removeDiscount() {
        this.discountedPrice = null;
    }

    // ── Flash Deal ───────────────────────────────────────────────────────────

    /**
     * Configura o actualiza el flash deal para este evento.
     * Sustituye a cualquier descuento anterior.
     *
     * @param enabled          si el flash deal está activo
     * @param hoursThreshold   horas antes del evento en que se activa (≥ 1)
     * @param discountPercent  porcentaje de descuento a aplicar (1–99)
     */
    public void configureFlashDeal(boolean enabled, Integer hoursThreshold, Integer discountPercent) {
        if (enabled) {
            if (hoursThreshold == null || hoursThreshold < 1) {
                throw new IllegalArgumentException("flashDealHoursThreshold must be >= 1");
            }
            if (discountPercent == null || discountPercent < 1 || discountPercent > 99) {
                throw new IllegalArgumentException("flashDealDiscountPercent must be between 1 and 99");
            }
        }
        endDiscount(); // una configuración nueva sustituye a la anterior, estuviera activa o no
        if (!enabled) return;
        this.flashDealEnabled         = true;
        this.flashDealHoursThreshold  = hoursThreshold;
        this.flashDealDiscountPercent = discountPercent;
    }

    /**
     * Fija un precio rebajado. Sustituye a cualquier descuento anterior y se activa en el
     * acto si procede; si no, lo activan la publicación o el scheduler.
     *
     * @param amount             precio exacto: mayor que 0 y menor que el original
     * @param startsHoursBefore  horas antes del evento en que empieza; null = ya (o al abrir la venta)
     * @param durationHours      cuánto dura una vez activo; null = hasta que se quite
     */
    public void setDiscount(BigDecimal amount, Integer startsHoursBefore, Integer durationHours, Instant now) {
        if (status == EventStatus.FINISHED || status == EventStatus.CANCELLED) {
            throw new InvalidEventTransitionException("El evento ya ha terminado o está cancelado: no se puede cambiar el precio");
        }
        if (eventDate != null && !eventDate.isAfter(now)) {
            throw new InvalidEventTransitionException("El evento ya ha empezado: no se puede cambiar el precio");
        }
        if (price == null) {
            throw new IncompleteEventException("Pon primero el precio de la entrada en la ficha");
        }
        BigDecimal target = amount.setScale(2, RoundingMode.HALF_UP);
        if (target.signum() <= 0 || target.compareTo(price.amount()) >= 0) {
            throw new IllegalArgumentException("El precio rebajado tiene que ser mayor que 0 y menor que el original");
        }
        if (startsHoursBefore != null && startsHoursBefore < 1) {
            throw new IllegalArgumentException("El descuento tiene que empezar al menos 1 hora antes del evento");
        }
        if (durationHours != null && durationHours < 1) {
            throw new IllegalArgumentException("El descuento tiene que durar al menos 1 hora");
        }
        endDiscount();
        this.flashDealEnabled         = true;
        this.flashDealPrice           = target;
        this.flashDealHoursThreshold  = startsHoursBefore;
        this.flashDealDurationHours   = durationHours;
        this.flashDealDiscountPercent = percentOff(target);
        applyDiscountIfDue(now);
    }

    /** Quita el descuento, activo o programado, y vuelve al precio original. */
    public void endDiscount() {
        removeDiscount();
        this.flashDealEnabled         = false;
        this.flashDealHoursThreshold  = null;
        this.flashDealDiscountPercent = null;
        this.flashDealApplied         = false;
        this.flashDealPrice           = null;
        this.flashDealDurationHours   = null;
        this.flashDealEndsAt          = null;
    }

    /** Activa el descuento si ya le toca. Devuelve si lo ha activado. */
    public boolean applyDiscountIfDue(Instant now) {
        if (!isFlashDealEligible(now)) return false;
        applyFlashDeal(now);
        return true;
    }

    /** Termina el descuento si se ha cumplido su duración. Devuelve si lo ha terminado. */
    public boolean endDiscountIfExpired(Instant now) {
        if (!flashDealApplied || flashDealEndsAt == null || now.isBefore(flashDealEndsAt)) return false;
        endDiscount();
        return true;
    }

    /**
     * Determina si este evento debe recibir el descuento ahora mismo. Solo con la venta
     * abierta: en borrador queda preparado hasta que se publique.
     *
     * @param now instante actual (inyectado para facilitar tests)
     */
    public boolean isFlashDealEligible(Instant now) {
        if (!flashDealEnabled || flashDealApplied) return false;
        if (status != EventStatus.PUBLISHED) return false;
        if (capacity == null || capacity.available() == 0) return false;
        if (eventDate == null || !eventDate.isAfter(now)) return false;
        return flashDealHoursThreshold == null
                || !now.isBefore(eventDate.minus(Duration.ofHours(flashDealHoursThreshold)));
    }

    private void applyFlashDeal(Instant now) {
        if (flashDealPrice != null) {
            this.discountedPrice = new Price(flashDealPrice, price.currency());
        } else {
            applyDiscount(new Percentage(flashDealDiscountPercent));
        }
        this.flashDealApplied = true;
        this.flashDealEndsAt  = flashDealDurationHours != null
                ? now.plus(Duration.ofHours(flashDealDurationHours)) : null;
    }

    private int percentOff(BigDecimal target) {
        int percent = BigDecimal.ONE.subtract(target.divide(price.amount(), 4, RoundingMode.HALF_UP))
                .movePointRight(2).setScale(0, RoundingMode.HALF_UP).intValue();
        return Math.max(1, Math.min(99, percent));
    }

    // ── Builder de estado (fluent setters) ───────────────────────────────────

    public Event withVersion(Long version) {
        this.version = version;
        return this;
    }

    public Event withGenres(Set<MusicGenre> genres) {
        this.genres = genres != null ? new java.util.HashSet<>(genres) : new java.util.HashSet<>();
        return this;
    }

    public Event withPrice(Price price) {
        this.price = price;
        if (flashDealEnabled) {
            if (flashDealPrice == null) {
                if (flashDealApplied) applyDiscount(new Percentage(flashDealDiscountPercent));
            } else if (price == null || flashDealPrice.compareTo(price.amount()) >= 0) {
                endDiscount(); // el nuevo precio ya es igual o más barato que la rebaja
            } else {
                this.flashDealDiscountPercent = percentOff(flashDealPrice);
            }
        }
        return this;
    }

    public Event withCapacity(Capacity capacity) {
        this.capacity = capacity;
        return this;
    }

    public Event withEventDate(Instant eventDate) {
        this.eventDate = eventDate;
        return this;
    }

    public Event withVenue(VenueSnapshot venueSnapshot) {
        this.venueSnapshot = venueSnapshot;
        return this;
    }

    public Event withRevealAt(Instant revealAt) {
        this.revealAt = revealAt;
        return this;
    }

    public Event withCoverImage(AssetId coverImage) {
        this.coverImage = coverImage;
        return this;
    }

    public Event withArtistIds(List<UUID> artistIds) {
        this.artistIds = artistIds != null ? new java.util.ArrayList<>(artistIds) : new java.util.ArrayList<>();
        return this;
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public EventId       getId()              { return id; }
    public Long          getVersion()         { return version; }
    public String        getTitle()           { return title; }
    public String        getDescription()     { return description; }
    public PromoterId    getPromoterId()      { return promoterId; }
    public EventStatus   getStatus()          { return status; }
    public Instant       getCreatedAt()       { return createdAt; }
    public Set<MusicGenre> getGenres()        { return java.util.Set.copyOf(genres); }
    public Price         getPrice()           { return price; }
    public Price         getDiscountedPrice() { return discountedPrice; }
    public Capacity      getCapacity()        { return capacity; }
    public Instant       getEventDate()       { return eventDate; }
    public VenueSnapshot getVenueSnapshot()   { return venueSnapshot; }
    public Instant       getRevealAt()        { return revealAt; }
    public AssetId       getCoverImage()      { return coverImage; }
    public List<UUID>    getArtistIds()       { return List.copyOf(artistIds); }

    // Flash Deal getters
    public boolean isFlashDealEnabled()          { return flashDealEnabled; }
    public Integer getFlashDealHoursThreshold()  { return flashDealHoursThreshold; }
    public Integer getFlashDealDiscountPercent() { return flashDealDiscountPercent; }
    public boolean isFlashDealApplied()          { return flashDealApplied; }
    public BigDecimal getFlashDealPrice()        { return flashDealPrice; }
    public Integer getFlashDealDurationHours()   { return flashDealDurationHours; }
    public Instant getFlashDealEndsAt()          { return flashDealEndsAt; }

    /** Precio efectivo: usa discountedPrice si existe, si no el original. */
    public Price effectivePrice() {
        return discountedPrice != null ? discountedPrice : price;
    }

    /** Incorpora una nueva valoración actualizando las medias de la comunidad. */
    public void addRating(int artist, int sound, int ambience,
                          int venue, int setlist, int overall) {
        this.ratingStats = this.ratingStats.withNewRating(
                artist, sound, ambience, venue, setlist, overall);
    }

    /** Reemplaza las stats con un conjunto recalculado (usado tras editar una review). */
    public void replaceRatingStats(int reviewCount,
                                   double avgOverall, double avgArtist,
                                   double avgSound, double avgAmbience,
                                   double avgVenue, double avgSetlist) {
        this.ratingStats = new EventRatingStats(
                reviewCount, avgOverall, avgArtist,
                avgSound, avgAmbience, avgVenue, avgSetlist);
    }

    public EventRatingStats getRatingStats() { return ratingStats; }
}
