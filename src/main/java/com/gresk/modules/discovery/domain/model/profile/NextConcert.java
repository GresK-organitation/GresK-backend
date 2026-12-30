package com.gresk.modules.discovery.domain.model.profile;

import java.time.LocalDate;

/** El próximo concierto de un artista, como se enseña en las listas. */
public record NextConcert(LocalDate date, String city) {}
