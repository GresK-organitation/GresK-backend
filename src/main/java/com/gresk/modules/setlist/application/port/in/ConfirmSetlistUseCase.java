package com.gresk.modules.setlist.application.port.in;

import com.gresk.modules.setlist.application.command.ConfirmSetlistCommand;
import com.gresk.modules.setlist.domain.model.Setlist;

/** Cierra el setlist de un concierto propio: ya no admite canciones ni votos. */
public interface ConfirmSetlistUseCase {

    Setlist execute(ConfirmSetlistCommand command);
}
