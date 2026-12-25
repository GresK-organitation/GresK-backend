package com.gresk.modules.journal.application.usecase;

import com.gresk.modules.journal.application.command.AddJournalMediaCommand;
import com.gresk.modules.journal.application.port.in.AddJournalMediaUseCase;
import com.gresk.modules.journal.application.port.in.DeleteJournalEntryUseCase;
import com.gresk.modules.journal.application.port.in.RemoveJournalMediaUseCase;
import com.gresk.modules.journal.domain.model.JournalEntry;
import com.gresk.modules.journal.domain.model.JournalMedia;
import com.gresk.modules.journal.domain.model.JournalMediaId;
import com.gresk.modules.journal.domain.port.out.JournalEntryRepository;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.port.out.UserTurnPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionOperations;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Los ficheros se suben y se borran fuera de la transacción. */
@Service
@RequiredArgsConstructor
public class JournalMediaService implements AddJournalMediaUseCase, RemoveJournalMediaUseCase, DeleteJournalEntryUseCase {

    private final JournalEntryRepository entries;
    private final JournalAccess access;
    private final JournalMediaStorage storage;
    private final UserTurnPort turn;
    private final TransactionOperations transaction;

    @Override
    public JournalEntry execute(AddJournalMediaCommand command) {
        // Antes de subir nada, para no gastar una subida que se va a rechazar.
        access.owned(command.entryId(), command.userId()).requireRoomFor(command.mediaType());
        return storage.uploadThen(command.mediaType(), command.file(), add -> transaction.execute(status -> {
            JournalEntry entry = ownedInTurn(command.entryId(), command.userId());
            add.accept(entry);
            return entries.save(entry);
        }));
    }

    @Override
    public void execute(UUID entryId, UUID userId, UUID mediaId) {
        Optional<JournalMedia> removed = transaction.execute(status -> {
            JournalEntry entry = ownedInTurn(entryId, userId);
            Optional<JournalMedia> media = entry.removeMedia(new JournalMediaId(mediaId));
            entries.save(entry);
            return media;
        });
        storage.delete(removed.stream().toList());
    }

    @Override
    public void execute(UUID entryId, UUID userId) {
        List<JournalMedia> orphans = transaction.execute(status -> {
            JournalEntry entry = ownedInTurn(entryId, userId);
            entries.delete(entry.getId());
            return entry.getMedia();
        });
        storage.delete(orphans);
    }

    /** Dos fotos a la vez entran una detrás de otra. */
    private JournalEntry ownedInTurn(UUID entryId, UUID userId) {
        turn.take("journal", UserId.of(userId));
        return access.owned(entryId, userId);
    }
}
