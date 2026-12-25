package com.gresk.modules.event.domain.model;

/** Las seis notas de una valoración, de 1 a 5. */
public record EventScores(int overall, int artist, int sound, int ambience, int venue, int setlist) {}
