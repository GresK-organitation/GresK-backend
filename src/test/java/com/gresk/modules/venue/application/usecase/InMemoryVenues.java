package com.gresk.modules.venue.application.usecase;

import com.gresk.modules.venue.domain.model.Venue;
import com.gresk.modules.venue.domain.model.valueobject.VerificationStatus;
import com.gresk.modules.venue.domain.port.out.VenueRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.VenueId;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

class InMemoryVenues implements VenueRepository {

    private final Map<VenueId, Venue> byId = new LinkedHashMap<>();

    int count() {
        return byId.size();
    }

    @Override
    public Venue save(Venue venue) {
        byId.put(venue.getId(), venue);
        return venue;
    }

    @Override
    public Optional<Venue> findById(VenueId id) {
        return Optional.ofNullable(byId.get(id));
    }

    @Override
    public boolean existsById(VenueId id) {
        return byId.containsKey(id);
    }

    @Override
    public Optional<Venue> findByExternalPlaceId(String externalPlaceId) {
        return byId.values().stream().filter(v -> externalPlaceId.equals(v.getExternalPlaceId())).findFirst();
    }

    @Override
    public PageResult<Venue> search(String text, VerificationStatus status, PageQuery page) {
        List<Venue> found = byId.values().stream()
                .filter(v -> v.getName().toLowerCase().contains(text.toLowerCase()))
                .filter(v -> status == null || v.getVerificationStatus() == status).toList();
        return new PageResult<>(found.stream().skip(page.offset()).limit(page.size()).toList(), page, found.size());
    }
}
