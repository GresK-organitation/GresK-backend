package com.gresk.modules.show.domain.port.out;

import com.gresk.modules.show.domain.model.ShowId;
import com.gresk.modules.show.domain.model.ShowLogEntry;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

/** La bitácora de las producciones: solo se añade. */
public interface ShowLogRepository {

    ShowLogEntry save(ShowLogEntry entry);

    /** De la más antigua a la más reciente. */
    PageResult<ShowLogEntry> findByShow(ShowId showId, PageQuery page);
}
