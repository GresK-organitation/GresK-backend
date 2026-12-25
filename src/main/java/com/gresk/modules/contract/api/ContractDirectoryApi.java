package com.gresk.modules.contract.api;

import java.util.List;
import java.util.UUID;

/** Los contratos de una promotora, para listarlos y buscarlos desde otros módulos. El último que se tocó, primero. */
public interface ContractDirectoryApi {

    /**
     * Los de una producción, estén vinculados a ella o a su ficha de venta.
     *
     * @param eventId {@code null} si no tiene ficha
     */
    List<ContractSummaryView> findByShow(UUID showId, UUID eventId, UUID promoterId);

    /** Los que están pendientes de asignar a una producción o de marcar como generales. */
    List<ContractSummaryView> findUnassigned(UUID promoterId, int limit);

    int countUnassigned(UUID promoterId);

    /** Los que tienen ese texto en el número o en el nombre de la contraparte. */
    List<ContractSummaryView> search(UUID promoterId, String text, int limit);
}
