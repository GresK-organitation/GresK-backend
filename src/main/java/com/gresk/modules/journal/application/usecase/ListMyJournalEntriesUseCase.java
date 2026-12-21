package com.gresk.modules.journal.application.usecase;

import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.modules.journal.application.query.ListMyJournalEntriesQuery;
import com.gresk.modules.journal.domain.model.JournalEntry;
import com.gresk.modules.journal.domain.port.out.JournalEntryFilter;
import com.gresk.modules.journal.domain.port.out.JournalEntryRepository;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ListMyJournalEntriesUseCase {

    private final JournalEntryRepository repository;

    @Transactional(readOnly = true)
    public PageResult<JournalEntry> execute(ListMyJournalEntriesQuery query) {
        return repository.findAll(toFilter(query), PageQuery.of(query.page(), query.size()));
    }

    private JournalEntryFilter toFilter(ListMyJournalEntriesQuery query) {
        return new JournalEntryFilter(
                UserId.from(query.userId()),
                Optional.ofNullable(query.artistId()).map(ArtistId::of),
                Optional.ofNullable(query.genre()),
                Optional.ofNullable(query.dateFrom()),
                Optional.ofNullable(query.dateTo())
        );
    }
}
