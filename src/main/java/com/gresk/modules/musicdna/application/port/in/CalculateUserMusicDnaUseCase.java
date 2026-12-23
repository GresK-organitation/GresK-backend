package com.gresk.modules.musicdna.application.port.in;

import com.gresk.shared.domain.id.UserId;

/** Calcula de nuevo el ADN musical de una persona. */
public interface CalculateUserMusicDnaUseCase {

    void execute(UserId userId);
}
