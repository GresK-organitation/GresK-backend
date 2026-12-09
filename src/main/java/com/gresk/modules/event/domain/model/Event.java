package com.gresk.modules.event.domain.model;

import com.gresk.modules.event.domain.exception.IncompleteEventException;
import com.gresk.modules.event.domain.exception.InvalidEventTransitionException;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.valueobject.AssetId;
import com.gresk.shared.domain.valueobject.Percentage;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class Event {

    private final EventId      id;
    private final PromoterId   promoterId;
    private final Instant      createdAt;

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
    private boolean flashDealApplied;          // true una vez aplicado por el scheduler

    private Event(EventId id, String title, PromoterId promoterId,
                  Set<MusicGenre> genres, Price price, Price discountedPrice,
                  Capacity capacity, Instant eventDate,
                  VenueSnapshot venueSnapshot, Instant revealAt,
                  AssetId coverImage, List<UUID> artistIds,
                  EventStatus status, Instant createdAt,
                  EventRatingStats ratingStats,
                  boolean flashDealEnabled, Integer flashDealHoursThreshold,
                  Integer flashDealDiscountPercent, boolean flashDealApplied,
                  String description) {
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
    }

    // ── Factorías ────────────────────────────────────────────────────────────

    public static Event create(String title, PromoterId promoterId) {
        return new Event(
                EventId.generate(), title, promoterId,
                null, null, null, null, null, null, null, null, null,
                EventStatus.DRAFT, Instant.now(), EventRatingStats.empty(),
                false, null, null, false, null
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
                                     String description) {
        return new Event(id, title, promoterId, genres, price, discountedPrice,
                capacity, eventDate, venueSnapshot, revealAt,
                coverImage, artistIds, status, createdAt, ratingStats,
                flashDealEnabled, flashDealHoursThreshold,
                flashDealDiscountPercent, flashDealApplied, description);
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
        BigDecimal newAmount = price.amount().subtract(reduction);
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
     * Siempre resetea flashDealApplied para que el scheduler pueda re-evaluar.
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
        } else {
            removeDiscount(); // restaura precio original si el deal ya estaba aplicado
        }
        this.flashDealEnabled         = enabled;
        this.flashDealHoursThreshold  = enabled ? hoursThreshold  : null;
        this.flashDealDiscountPercent = enabled ? discountPercent : null;
        this.flashDealApplied         = false;
    }

    /**
     * Determina si este evento debe recibir el descuento flash deal ahora mismo.
     * Usado tanto por el scheduler como por UpdateFlashDealUseCase.
     *
     * @param now instante actual (inyectado para facilitar tests)
     */
    public boolean isFlashDealEligible(Instant now) {
        if (!flashDealEnabled || flashDealApplied) return false;
        if (capacity == null || capacity.available() == 0) return false;
        if (eventDate == null || !eventDate.isAfter(now)) return false;
        long hoursUntilEvent = Duration.between(now, eventDate).toHours();
        return hoursUntilEvent <= flashDealHoursThreshold;
    }

    /**
     * Aplica el descuento configurado y marca el flash deal como aplicado.
     * Reutiliza applyDiscount() que ya existe en el dominio.
     */
    public void applyFlashDeal() {
        if (flashDealDiscountPercent == null) {
            throw new IllegalStateException("Cannot apply flash deal: discountPercent not set");
        }
        applyDiscount(new Percentage(flashDealDiscountPercent));
        this.flashDealApplied = true;
    }

    // ── Builder de estado (fluent setters) ───────────────────────────────────

    public Event withGenres(Set<MusicGenre> genres) {
        this.genres = genres != null ? new java.util.HashSet<>(genres) : new java.util.HashSet<>();
        return this;
    }

    public Event withPrice(Price price) {
        this.price = price;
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
