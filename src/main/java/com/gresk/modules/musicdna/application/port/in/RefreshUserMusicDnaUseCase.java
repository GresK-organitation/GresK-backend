package com.gresk.modules.musicdna.application.port.in;

import com.gresk.shared.domain.id.UserId;

/** Calcula el ADN musical de una persona solo si no lo tiene o tiene más de 30 días. */
public interface RefreshUserMusicDnaUseCase {

    void execute(UserId userId);
}
