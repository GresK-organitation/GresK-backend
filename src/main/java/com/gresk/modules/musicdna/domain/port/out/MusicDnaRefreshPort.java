package com.gresk.modules.musicdna.domain.port.out;

import com.gresk.shared.domain.id.UserId;

/** Pone al día un ADN musical en segundo plano, sin hacer esperar a quien lo está mirando. */
public interface MusicDnaRefreshPort {

    void refreshLater(UserId userId);
}
