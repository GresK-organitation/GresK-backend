package com.gresk.modules.journal.application.usecase;

import com.gresk.modules.journal.application.command.CreateJournalEntryCommand;
import com.gresk.modules.journal.application.dto.BulkCreateResult;
import com.gresk.modules.journal.application.port.in.CreateJournalEntryUseCase;
import com.gresk.modules.journal.application.port.in.ImportJournalEntriesUseCase;
import com.gresk.modules.journal.domain.model.JournalEntry;
import com.gresk.shared.domain.exception.DomainException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/** Sin transacción propia: cada entrada se guarda en la suya. */
@Service
@RequiredArgsConstructor
public class ImportJournalEntriesService implements ImportJournalEntriesUseCase {

    private final CreateJournalEntryUseCase createEntry;

    @Override
    public BulkCreateResult execute(List<CreateJournalEntryCommand> commands) {
        List<JournalEntry> created = new ArrayList<>();
        List<BulkCreateResult.Failure> failures = new ArrayList<>();
        for (int i = 0; i < commands.size(); i++) {
            try {
                created.add(createEntry.execute(commands.get(i)));
            } catch (DomainException e) {
                failures.add(new BulkCreateResult.Failure(i, e.getMessage()));
            }
        }
        return new BulkCreateResult(created, failures);
    }
}
