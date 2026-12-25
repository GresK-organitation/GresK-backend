package com.gresk.modules.promoter.application.usecase;



import com.gresk.modules.promoter.domain.model.Promoter;
import com.gresk.modules.promoter.domain.port.out.PromoterRepository;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.id.AccountId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Address;
import com.gresk.shared.domain.valueobject.AssetId;
import com.gresk.shared.domain.valueobject.City;
import com.gresk.shared.domain.valueobject.Description;
import com.gresk.shared.domain.valueobject.Email;
import com.gresk.shared.domain.valueobject.Name;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

class InMemoryPromoters implements PromoterRepository {

    private final Map<PromoterId, Promoter> byId = new HashMap<>();
    RuntimeException saveFailure;

    UUID given(String city) {
        Promoter promoter = Promoter.create(AccountId.generate(), Email.of("sala@example.com"), Name.of("Sala"),
                new Address("Carrer Nou 1", City.of(city), "España"), Description.of(null), AssetId.of(null),
                Set.of(MusicGenre.ROCK), null, null);
        save(promoter);
        return promoter.getId().value();
    }

    Promoter get(UUID id) {
        return byId.get(PromoterId.of(id));
    }

    @Override
    public Optional<Promoter> findById(PromoterId id) {
        return Optional.ofNullable(byId.get(id));
    }

    @Override
    public boolean existsById(PromoterId id) {
        return byId.containsKey(id);
    }

    @Override
    public void save(Promoter promoter) {
        if (saveFailure != null) throw saveFailure;
        byId.put(promoter.getId(), promoter);
    }
}
