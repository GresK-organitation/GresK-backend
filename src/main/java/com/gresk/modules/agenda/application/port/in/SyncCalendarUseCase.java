package com.gresk.modules.agenda.application.port.in;

import com.gresk.modules.agenda.application.dto.SyncResult;

import java.util.UUID;

public interface SyncCalendarUseCase {

    SyncResult execute(UUID accountId, UUID promoterId);
}
