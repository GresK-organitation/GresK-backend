package com.gresk.modules.journal.application.port.in;

import com.gresk.shared.domain.MusicGenre;

import java.util.List;

/** Criterios que se proponen al valorar un concierto de un género. Sin género, los generales. */
public interface GetSuggestedRatingCriteriaUseCase {

    List<String> execute(MusicGenre genre);
}
