package com.gresk.modules.show.application.port.in;

import com.gresk.modules.show.application.command.SetListingDraftCommand;
import com.gresk.modules.show.domain.model.Show;

/** Crea o cambia la ficha de venta: un evento en borrador que nadie ve hasta abrir la venta. */
public interface SetListingDraftUseCase {
    Show execute(SetListingDraftCommand command);
}
