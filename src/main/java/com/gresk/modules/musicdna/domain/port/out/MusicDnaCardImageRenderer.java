package com.gresk.modules.musicdna.domain.port.out;

import com.gresk.modules.musicdna.domain.model.UserMusicDna;

/**
 * Renderiza la carta exportable como PNG a partir de un ADN ya calculado.
 * Solo recibe {@link UserMusicDna} (scores/labels agregados) — nunca debe
 * pasarse nada más específico (fechas, venues, artistas), para que la
 * carta no filtre hábitos de consumo concretos del usuario.
 */
public interface MusicDnaCardImageRenderer {
    byte[] renderPng(UserMusicDna dna);
}
