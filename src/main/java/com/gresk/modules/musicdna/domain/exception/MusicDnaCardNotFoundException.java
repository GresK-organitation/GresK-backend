package com.gresk.modules.musicdna.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

/** No hay ninguna carta con ese enlace. Comparte código con el ADN que no existe, que es el que ya recibían los clientes. */
public class MusicDnaCardNotFoundException extends NotFoundException {

    public MusicDnaCardNotFoundException() {
        super("MUSIC_DNA_NOT_FOUND", "No existe esa carta de ADN musical");
    }
}
