package com.gresk.modules.user.domain.port.out;

import com.gresk.modules.user.domain.model.EventRecommendation;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.valueobject.City;

import java.util.List;
import java.util.Set;

/** Próximos conciertos que encajan con los gustos de un fan. */
public interface EventRecommendationPort {

    /** Hasta tres, el más cercano primero: en su ciudad o, si no hay ninguno, en cualquiera. */
    List<EventRecommendation> findTopEvents(City city, Set<MusicGenre> genres);
}
