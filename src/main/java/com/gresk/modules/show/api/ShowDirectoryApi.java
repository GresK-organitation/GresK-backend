package com.gresk.modules.show.api;

import java.util.List;
import java.util.UUID;

/** Las producciones de una promotora, para listarlas y buscarlas desde otros módulos. */
public interface ShowDirectoryApi {

    /** @throws com.gresk.shared.domain.exception.NotFoundException {@code SHOW_NOT_FOUND} si no existe o es de otra promotora */
    ShowSummaryView get(UUID showId, UUID promoterId);

    /** Las que no están liquidadas ni canceladas, la fecha más lejana primero y las que no tienen fecha al final. */
    List<ShowSummaryView> findOpen(UUID promoterId, int limit);

    /** Las que tienen ese texto en el nombre o en la sala, en el mismo orden. */
    List<ShowSummaryView> search(UUID promoterId, String text, int limit);
}
