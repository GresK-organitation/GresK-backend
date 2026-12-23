package com.gresk.modules.journal.application.usecase;

import com.gresk.modules.journal.domain.model.JournalEntry;
import com.gresk.modules.journal.domain.port.out.JournalEntryRepository;
import com.gresk.modules.social.api.SocialApi;
import com.gresk.modules.user.api.UserApi;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Fotos y vídeos de un concierto para su ficha: las tuyas y las de la gente que sigues.
 * No salen las de desconocidos: al subirlas, la app promete que solo las ven los seguidores.
 */
@Service
@RequiredArgsConstructor
public class ListEventJournalUseCase {

    private static final int MAX_FOLLOWING = 500;
    private static final int MAX_ENTRIES = 50;

    private final SocialApi social;
    private final UserApi users;
    private final JournalEntryRepository journalEntryRepository;

    @Transactional(readOnly = true)
    public List<FollowingJournalEntry> execute(String eventId, String currentUserId) {
        UserId me = UserId.from(currentUserId);
        List<UserId> following = social.findFollowing(me.value(), MAX_FOLLOWING).stream().map(UserId::of).toList();
        List<JournalEntry> entries = journalEntryRepository.findEventMedia(
                EventId.of(eventId), following.isEmpty() ? List.of(me) : following, me, MAX_ENTRIES);
        if (entries.isEmpty()) return List.of();

        Map<UserId, String> names = new HashMap<>();
        users.findAll(entries.stream().map(e -> e.getUserId().value()).distinct().toList())
                .forEach(u -> names.put(UserId.of(u.id()), u.name()));

        return entries.stream()
                .map(e -> new FollowingJournalEntry(e, names.get(e.getUserId())))
                .toList();
    }
}
