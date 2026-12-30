package com.gresk.modules.musicdna.domain.port.out;

import com.gresk.modules.musicdna.domain.model.UserMusicDna;

/** Dibuja la carta que se comparte. Solo recibe notas y etiquetas: en la imagen no puede salir nada que diga dónde ha estado. */
public interface MusicDnaCardRendererPort {

    /** @return la imagen en PNG */
    byte[] renderPng(UserMusicDna dna);
}
