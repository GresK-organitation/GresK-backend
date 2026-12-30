package com.gresk.modules.journal.application.usecase;

import com.gresk.modules.journal.api.JournalApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JournalApiService implements JournalApi {

    private final JournalAccess access;

    @Override
    public boolean isVisibleTo(UUID entryId, UUID viewerId) {
        return access.find(entryId).filter(entry -> access.canSee(entry, viewerId)).isPresent();
    }
}
