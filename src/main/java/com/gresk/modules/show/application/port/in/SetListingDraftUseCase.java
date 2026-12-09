package com.gresk.modules.show.application.port.in;

import com.gresk.modules.show.application.command.SetListingDraftCommand;
import com.gresk.modules.show.domain.model.Show;

/**
 * Crea o actualiza la ficha de venta pública (borrador de {@code Event}, nunca publicado)
 * vinculada a este show. Se puede invocar en cualquier estado que permita
 * {@code ShowStatus.allowsListingDraftEdits()} -- desde el primer momento del formulario único
 * de creación, sin esperar a {@code CONFIRMADO}/{@code EN_VENTA}.
 */
public interface SetListingDraftUseCase {
    Show execute(SetListingDraftCommand command);
}
