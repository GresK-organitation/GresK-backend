package com.gresk.modules.journal.application.usecase;

import com.gresk.modules.journal.domain.exception.JournalEntryNotFoundException;
import com.gresk.modules.journal.domain.model.JournalEntry;
import com.gresk.modules.journal.domain.port.out.JournalEntryRepository;
import com.gresk.modules.journal.domain.port.out.JournalReportRepository;
import com.gresk.modules.social.api.SocialApi;
import com.gresk.shared.domain.id.JournalEntryId;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/** Quién puede leer y cambiar cada entrada. Una ajena que no se puede ver responde igual que si no existiera. */
@Component
@RequiredArgsConstructor
class JournalAccess {

    private final JournalEntryRepository entries;
    private final JournalReportRepository reports;
    private final SocialApi social;

    JournalEntry owned(UUID entryId, UUID userId) {
        return find(entryId).filter(entry -> entry.belongsTo(UserId.of(userId))).orElseThrow(JournalEntryNotFoundException::new);
    }

    JournalEntry visible(UUID entryId, UUID viewerId) {
        return find(entryId).filter(entry -> canSee(entry, viewerId)).orElseThrow(JournalEntryNotFoundException::new);
    }

    Optional<JournalEntry> find(UUID entryId) {
        return entries.findById(JournalEntryId.of(entryId));
    }

    boolean canSee(JournalEntry entry, UUID viewerId) {
        if (entry.belongsTo(UserId.of(viewerId))) return true;
        return entry.isPublic() && !reports.isRemoved(entry.getId()) && social.canSeeActivityOf(viewerId, entry.getUserId().value());
    }
}
