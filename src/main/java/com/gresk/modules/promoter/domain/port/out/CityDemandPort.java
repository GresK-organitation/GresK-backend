package com.gresk.modules.promoter.domain.port.out;

import com.gresk.modules.promoter.domain.model.CityDemandLead;
import com.gresk.modules.promoter.domain.model.CityDemandMilestone;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.CitySlug;

import java.time.Instant;
import java.util.List;

/** Los votos «tráelo a mi ciudad» de los fans. Son datos de mercado: no dependen de la promotora que pregunta, salvo los hitos. */
public interface CityDemandPort {

    /** Los artistas con ese mínimo de votos activos en la ciudad, los más votados primero. */
    List<CityDemandLead> findLeads(CitySlug city, int minVotes, int limit);

    /** Cuántos artistas tienen al menos un voto activo en la ciudad. */
    long countLeads(CitySlug city);

    long countNewVotes(CitySlug city, Instant since);

    /**
     * Los hitos de votos alcanzados desde esa fecha en la ciudad, y en cualquiera si el artista es de la promotora. Solo el mayor de
     * cada artista en cada ciudad, el más reciente primero.
     */
    List<CityDemandMilestone> findMilestones(PromoterId promoterId, CitySlug city, Instant since);
}
