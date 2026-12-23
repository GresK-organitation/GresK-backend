package com.gresk.modules.curation.application.port.in;

import com.gresk.modules.curation.application.command.AddListItemCommand;
import com.gresk.modules.curation.domain.model.CuratedList;

/** Su dueño añade al final una reseña o una entrada del diario que pueda ver. */
public interface AddListItemUseCase {

    CuratedList execute(AddListItemCommand command);
}
