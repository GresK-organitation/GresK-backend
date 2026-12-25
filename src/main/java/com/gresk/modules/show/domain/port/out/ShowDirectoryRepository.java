package com.gresk.modules.show.domain.port.out;

import com.gresk.modules.show.api.ShowSummaryView;
import com.gresk.shared.domain.id.PromoterId;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Lee lo justo de cada producción para listarla, sin su simulación ni su liquidación. */
public interface ShowDirectoryRepository {

    Optional<ShowSummaryView> find(UUID showId, PromoterId promoterId);

    List<ShowSummaryView> findOpen(PromoterId promoterId, int limit);

    List<ShowSummaryView> search(PromoterId promoterId, String text, int limit);
}
