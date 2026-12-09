package com.gresk.modules.setlist.application.port.in;

import com.gresk.modules.setlist.application.usecase.ConfirmSetlistCommand;
import com.gresk.modules.setlist.domain.model.Setlist;

public interface ConfirmSetlistPort {
    Setlist execute(ConfirmSetlistCommand command);
}
