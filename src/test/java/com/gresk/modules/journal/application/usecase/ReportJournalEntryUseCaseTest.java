package com.gresk.modules.journal.application.usecase;

import com.gresk.modules.journal.domain.exception.InvalidJournalEntryException;
import com.gresk.modules.journal.domain.exception.JournalEntryForbiddenException;
import com.gresk.modules.journal.domain.model.JournalEntry;
import com.gresk.modules.journal.domain.model.JournalEntryId;
import com.gresk.modules.journal.domain.port.out.JournalReportRepository;
import com.gresk.modules.user.domain.model.UserId;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ReportJournalEntryUseCaseTest {

    private final GetJournalEntryUseCase get = mock(GetJournalEntryUseCase.class);
    private final JournalReportRepository reports = mock(JournalReportRepository.class);
    private final ReportJournalEntryUseCase useCase = new ReportJournalEntryUseCase(get, reports);

    private final String entryId = UUID.randomUUID().toString();
    private final String author = UUID.randomUUID().toString();
    private final String viewer = UUID.randomUUID().toString();

    private void entryByAuthor(String reader) {
        JournalEntry entry = mock(JournalEntry.class);
        when(entry.getUserId()).thenReturn(UserId.from(author));
        when(get.execute(entryId, reader)).thenReturn(entry);
    }

    @Test
    void reportaUnaEntradaAjenaVisible() {
        entryByAuthor(viewer);

        useCase.execute(entryId, viewer);

        verify(reports).report(JournalEntryId.of(entryId), UserId.from(viewer));
    }

    @Test
    void noPermiteReportarLaPropia() {
        entryByAuthor(author);

        assertThrows(InvalidJournalEntryException.class, () -> useCase.execute(entryId, author));
        verify(reports, never()).report(any(), any());
    }

    @Test
    void noPermiteReportarLoQueNoPuedeVer() {
        when(get.execute(entryId, viewer)).thenThrow(new JournalEntryForbiddenException("privada"));

        assertThrows(JournalEntryForbiddenException.class, () -> useCase.execute(entryId, viewer));
        verify(reports, never()).report(any(), any());
    }
}
