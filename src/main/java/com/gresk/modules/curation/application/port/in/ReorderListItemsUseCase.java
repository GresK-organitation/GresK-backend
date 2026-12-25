package com.gresk.modules.curation.application.port.in;

import com.gresk.modules.curation.application.command.ReorderListItemsCommand;
import com.gresk.modules.curation.domain.model.CuratedList;

/** Su dueño cambia el orden de los elementos. */
public interface ReorderListItemsUseCase {

    CuratedList execute(ReorderListItemsCommand command);
}
