package com.gresk.modules.journal.application.usecase;

import com.gresk.modules.journal.application.port.in.GetJournalEntryUseCase;
import com.gresk.modules.journal.application.port.in.ListMyJournalEntriesUseCase;
import com.gresk.modules.journal.application.query.ListMyJournalEntriesQuery;
import com.gresk.modules.journal.domain.model.JournalEntry;
import com.gresk.modules.journal.domain.port.out.JournalEntryFilter;
import com.gresk.modules.journal.domain.port.out.JournalEntryRepository;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetJournalEntryService implements GetJournalEntryUseCase, ListMyJournalEntriesUseCase {

    private final JournalEntryRepository entries;
    private final JournalAccess access;

    @Override
    public JournalEntry execute(UUID entryId, UUID viewerId) {
        return access.visible(entryId, viewerId);
    }

    @Override
    public PageResult<JournalEntry> execute(ListMyJournalEntriesQuery query) {
        ArtistId artist = query.artistId() == null ? null : ArtistId.of(query.artistId());
        return entries.find(new JournalEntryFilter(UserId.of(query.userId()), artist, query.genre(), query.from(), query.to()), query.page());
    }
}
