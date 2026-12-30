package com.gresk.modules.venue.domain.model;

import com.gresk.shared.domain.id.VenueId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.modules.venue.domain.exception.CapacityConfigurationNotFoundException;
import com.gresk.modules.venue.domain.exception.DuplicateCapacityConfigurationException;
import com.gresk.modules.venue.domain.exception.InvalidVenueDataException;
import com.gresk.modules.venue.domain.model.valueobject.CapacityConfiguration;
import com.gresk.modules.venue.domain.model.valueobject.CurfewPolicy;
import com.gresk.modules.venue.domain.model.valueobject.EvacuationPlan;
import com.gresk.modules.venue.domain.model.valueobject.LoadingDockSpec;
import com.gresk.modules.venue.domain.model.valueobject.MunicipalLicense;
import com.gresk.modules.venue.domain.model.valueobject.VerificationStatus;
import com.gresk.shared.domain.valueobject.Address;
import com.gresk.shared.domain.valueobject.Coordinates;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Una sala del catálogo de Gresk, con su ficha técnica: aforos, horario límite, evacuación, licencias y carga y descarga.
 *
 * <p>No tiene promotora propietaria: cualquiera puede usarla, y así no se duplica la ficha del mismo sitio. La mantiene
 * el equipo de Gresk; quien propuso la sala solo puede completarla mientras no esté verificada.
 */
public final class Venue {

    private final VenueId    id;
    private final PromoterId createdByPromoterId; // trazabilidad de quién lo dio de alta, no implica propiedad
    private final Instant    createdAt;

    private String                     name;
    private Address                    address;
    private Coordinates                coordinates;   // null si no se geolocalizó al registrar el recinto
    private String                     externalPlaceId; // id de Google Places, null si se registró a mano
    private List<CapacityConfiguration> capacityConfigurations;
    private CurfewPolicy               curfewPolicy;
    private EvacuationPlan             evacuationPlan;
    private List<MunicipalLicense>     licenses;
    private LoadingDockSpec            loadingDockSpec;
    private boolean                    active;
    private VerificationStatus         verificationStatus;
    private Instant                    verifiedAt;
    private String                     verifiedBy;
    private Instant                    updatedAt;

    private Venue(VenueId id, PromoterId createdByPromoterId, Instant createdAt, String name, Address address,
                  Coordinates coordinates, String externalPlaceId,
                  List<CapacityConfiguration> capacityConfigurations, CurfewPolicy curfewPolicy,
                  EvacuationPlan evacuationPlan, List<MunicipalLicense> licenses,
                  LoadingDockSpec loadingDockSpec, boolean active, VerificationStatus verificationStatus,
                  Instant verifiedAt, String verifiedBy, Instant updatedAt) {
        this.id                     = id;
        this.createdByPromoterId    = createdByPromoterId;
        this.createdAt              = createdAt;
        this.name                   = name;
        this.address                = address;
        this.coordinates            = coordinates;
        this.externalPlaceId        = externalPlaceId;
        this.capacityConfigurations = capacityConfigurations != null ? new ArrayList<>(capacityConfigurations) : new ArrayList<>();
        this.curfewPolicy           = curfewPolicy;
        this.evacuationPlan         = evacuationPlan;
        this.licenses               = licenses != null ? new ArrayList<>(licenses) : new ArrayList<>();
        this.loadingDockSpec        = loadingDockSpec;
        this.active                 = active;
        this.verificationStatus     = verificationStatus;
        this.verifiedAt             = verifiedAt;
        this.verifiedBy             = verifiedBy;
        this.updatedAt              = updatedAt;
    }

    // ── Factories ────────────────────────────────────────────────────────────

    /** Alta propuesta por una promotora: queda pendiente hasta que un ADMIN de Gresk la verifique. */
    public static Venue propose(PromoterId createdByPromoterId, String name, Address address,
                                 Coordinates coordinates, String externalPlaceId) {
        return create(createdByPromoterId, name, address, coordinates, externalPlaceId,
                VerificationStatus.PENDING_VERIFICATION, null, null);
    }

    /** Alta hecha directamente por el equipo de Gresk: nace verificada. */
    public static Venue registerVerified(UUID adminId, String name, Address address,
                                          Coordinates coordinates, String externalPlaceId) {
        return create(null, name, address, coordinates, externalPlaceId,
                VerificationStatus.VERIFIED, Instant.now(), adminId.toString());
    }

    private static Venue create(PromoterId createdByPromoterId, String name, Address address,
                                 Coordinates coordinates, String externalPlaceId,
                                 VerificationStatus status, Instant verifiedAt, String verifiedBy) {
        if (name == null || name.isBlank()) throw new InvalidVenueDataException("La sala necesita un nombre.");
        Objects.requireNonNull(address, "address");
        Instant now = Instant.now();
        return new Venue(VenueId.generate(), createdByPromoterId, now, name, address, coordinates, externalPlaceId,
                List.of(), null, null, List.of(), null, true, status, verifiedAt, verifiedBy, now);
    }

    public static Venue reconstitute(VenueId id, PromoterId createdByPromoterId, Instant createdAt, String name,
                                      Address address, Coordinates coordinates, String externalPlaceId,
                                      List<CapacityConfiguration> capacityConfigurations, CurfewPolicy curfewPolicy,
                                      EvacuationPlan evacuationPlan, List<MunicipalLicense> licenses,
                                      LoadingDockSpec loadingDockSpec, boolean active,
                                      VerificationStatus verificationStatus, Instant verifiedAt, String verifiedBy,
                                      Instant updatedAt) {
        return new Venue(id, createdByPromoterId, createdAt, name, address, coordinates, externalPlaceId,
                capacityConfigurations, curfewPolicy, evacuationPlan, licenses, loadingDockSpec, active,
                verificationStatus, verifiedAt, verifiedBy, updatedAt);
    }

    // ── Behavior ─────────────────────────────────────────────────────────────

    public void addCapacityConfiguration(CapacityConfiguration configuration) {
        boolean exists = capacityConfigurations.stream().anyMatch(c -> c.code().equals(configuration.code()));
        if (exists) {
            throw new DuplicateCapacityConfigurationException(configuration.code());
        }
        capacityConfigurations.add(configuration);
        touch();
    }

    public CapacityConfiguration requireCapacityConfiguration(String code) {
        return capacityConfigurations.stream()
                .filter(c -> c.code().equalsIgnoreCase(code))
                .findFirst()
                .orElseThrow(() -> new CapacityConfigurationNotFoundException(code));
    }

    public void updateCurfewPolicy(CurfewPolicy curfewPolicy) {
        this.curfewPolicy = curfewPolicy;
        touch();
    }

    public void updateEvacuationPlan(EvacuationPlan evacuationPlan) {
        this.evacuationPlan = evacuationPlan;
        touch();
    }

    public void updateLoadingDockSpec(LoadingDockSpec loadingDockSpec) {
        this.loadingDockSpec = loadingDockSpec;
        touch();
    }

    /** Añade o sustituye (mismo tipo) una licencia municipal vigente. */
    public void registerLicense(MunicipalLicense license) {
        licenses.removeIf(l -> l.type() == license.type());
        licenses.add(license);
        touch();
    }

    /** El equipo de Gresk siempre puede; una promotora, solo la sala que ella propuso y mientras no esté verificada. */
    public boolean canBeEditedBy(VenueEditor editor) {
        return editor.admin() || (!isVerified() && editor.isPromoter(createdByPromoterId));
    }

    public void verify(UUID adminId) {
        this.verificationStatus = VerificationStatus.VERIFIED;
        this.verifiedAt         = Instant.now();
        this.verifiedBy         = adminId.toString();
        touch();
    }

    private void touch() {
        this.updatedAt = Instant.now();
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public VenueId                      getId()                     { return id; }
    public PromoterId                   getCreatedByPromoterId()    { return createdByPromoterId; }
    public Instant                      getCreatedAt()               { return createdAt; }
    public String                       getName()                   { return name; }
    public Address                      getAddress()                { return address; }
    public Coordinates                  getCoordinates()            { return coordinates; }
    public String                       getExternalPlaceId()        { return externalPlaceId; }
    public List<CapacityConfiguration>  getCapacityConfigurations() { return List.copyOf(capacityConfigurations); }
    public CurfewPolicy                 getCurfewPolicy()           { return curfewPolicy; }
    public EvacuationPlan               getEvacuationPlan()         { return evacuationPlan; }
    public List<MunicipalLicense>       getLicenses()               { return List.copyOf(licenses); }
    public LoadingDockSpec              getLoadingDockSpec()        { return loadingDockSpec; }
    public boolean                      isActive()                  { return active; }
    public VerificationStatus           getVerificationStatus()     { return verificationStatus; }
    public boolean                      isVerified()                { return verificationStatus == VerificationStatus.VERIFIED; }
    public Instant                      getVerifiedAt()             { return verifiedAt; }
    public String                       getVerifiedBy()             { return verifiedBy; }
    public Instant                      getUpdatedAt()              { return updatedAt; }
}
