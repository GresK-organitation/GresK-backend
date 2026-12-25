package com.gresk.modules.venue.infrastructure.persistence.mapper;

import com.fasterxml.jackson.core.type.TypeReference;
import com.gresk.modules.venue.domain.model.Venue;
import com.gresk.modules.venue.domain.model.valueobject.CapacityConfiguration;
import com.gresk.modules.venue.domain.model.valueobject.CurfewPolicy;
import com.gresk.modules.venue.domain.model.valueobject.EvacuationPlan;
import com.gresk.modules.venue.domain.model.valueobject.LoadingDockSpec;
import com.gresk.modules.venue.domain.model.valueobject.MunicipalLicense;
import com.gresk.modules.venue.infrastructure.persistence.entity.VenueEntity;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.VenueId;
import com.gresk.shared.domain.valueobject.Address;
import com.gresk.shared.domain.valueobject.AssetId;
import com.gresk.shared.domain.valueobject.City;
import com.gresk.shared.domain.valueobject.Coordinates;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class VenueEntityMapper {

    private final JsonColumns json;

    public Venue toDomain(VenueEntity e) {
        Address address = new Address(e.getAddressStreet(), City.of(e.getAddressCity()), e.getAddressCountry());
        Coordinates coordinates = (e.getLatitude() != null && e.getLongitude() != null)
                ? Coordinates.of(e.getLatitude(), e.getLongitude()) : null;

        CurfewPolicy curfew = e.getCurfewHardCutoff() == null ? null : new CurfewPolicy(
                e.getCurfewHardCutoff(), e.getCurfewMaxDecibels(),
                e.getCurfewRestrictedDaysJson() == null ? Set.of()
                        : json.read(e.getCurfewRestrictedDaysJson(), new TypeReference<Set<DayOfWeek>>() {}),
                e.getCurfewNotes());

        EvacuationPlan evacuationPlan = e.getEvacDocumentAssetId() == null ? null : new EvacuationPlan(
                AssetId.of(e.getEvacDocumentAssetId()), e.getEvacCertifiedCapacity(),
                e.getEvacLastReviewedAt(), e.getEvacReviewedBy());

        LoadingDockSpec dockSpec = e.getDockAccessHeightM() == null ? null : new LoadingDockSpec(
                e.getDockAccessHeightM().doubleValue(), e.getDockAccessWidthM().doubleValue(),
                e.getDockMaxVehicleKg().doubleValue(), e.getDockWindowStart(), e.getDockWindowEnd(),
                e.getDockCount(), e.getDockNotes());

        return Venue.reconstitute(
                new VenueId(e.getId()),
                e.getCreatedByPromoterId() != null ? PromoterId.of(e.getCreatedByPromoterId()) : null,
                e.getCreatedAt(),
                e.getName(), address, coordinates, e.getExternalPlaceId(),
                json.read(e.getCapacityConfigurationsJson(), new TypeReference<List<CapacityConfiguration>>() {}),
                curfew, evacuationPlan,
                json.read(e.getLicensesJson(), new TypeReference<List<MunicipalLicense>>() {}),
                dockSpec, e.isActive(), e.getVerificationStatus(), e.getVerifiedAt(), e.getVerifiedBy(),
                e.getUpdatedAt()
        );
    }

    public VenueEntity toEntity(Venue v) {
        CurfewPolicy curfew = v.getCurfewPolicy();
        EvacuationPlan evac = v.getEvacuationPlan();
        LoadingDockSpec dock = v.getLoadingDockSpec();

        return VenueEntity.builder()
                .id(v.getId().value())
                .createdByPromoterId(v.getCreatedByPromoterId() != null ? v.getCreatedByPromoterId().value() : null)
                .name(v.getName())
                .addressStreet(v.getAddress().street())
                .addressCity(v.getAddress().city().value())
                .addressCountry(v.getAddress().country())
                .latitude(v.getCoordinates() != null ? v.getCoordinates().latitude() : null)
                .longitude(v.getCoordinates() != null ? v.getCoordinates().longitude() : null)
                .externalPlaceId(v.getExternalPlaceId())
                .capacityConfigurationsJson(json.write(v.getCapacityConfigurations()))
                .curfewHardCutoff(curfew != null ? curfew.hardCutoff() : null)
                .curfewMaxDecibels(curfew != null ? curfew.maxDecibels() : null)
                .curfewRestrictedDaysJson(curfew != null ? json.write(curfew.restrictedDays()) : null)
                .curfewNotes(curfew != null ? curfew.notes() : null)
                .evacDocumentAssetId(evac != null ? evac.documentAsset().value() : null)
                .evacCertifiedCapacity(evac != null ? evac.certifiedCapacity() : null)
                .evacLastReviewedAt(evac != null ? evac.lastReviewedAt() : null)
                .evacReviewedBy(evac != null ? evac.reviewedBy() : null)
                .licensesJson(json.write(v.getLicenses()))
                .dockAccessHeightM(dock != null ? BigDecimal.valueOf(dock.accessHeightMeters()) : null)
                .dockAccessWidthM(dock != null ? BigDecimal.valueOf(dock.accessWidthMeters()) : null)
                .dockMaxVehicleKg(dock != null ? BigDecimal.valueOf(dock.maxVehicleWeightKg()) : null)
                .dockWindowStart(dock != null ? dock.windowStart() : null)
                .dockWindowEnd(dock != null ? dock.windowEnd() : null)
                .dockCount(dock != null ? dock.dockCount() : null)
                .dockNotes(dock != null ? dock.notes() : null)
                .active(v.isActive())
                .verificationStatus(v.getVerificationStatus())
                .verifiedAt(v.getVerifiedAt())
                .verifiedBy(v.getVerifiedBy())
                .createdAt(v.getCreatedAt())
                .updatedAt(v.getUpdatedAt())
                .build();
    }
}
