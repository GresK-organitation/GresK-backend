package com.gresk.modules.journal.application.usecase;

import com.gresk.modules.journal.application.dto.AuthoredJournalEntry;
import com.gresk.modules.journal.application.port.in.ListEventJournalUseCase;
import com.gresk.modules.journal.application.port.in.ListFollowingJournalUseCase;
import com.gresk.modules.journal.domain.port.out.JournalEntryRepository;
import com.gresk.modules.social.api.SocialApi;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListFriendsJournalService implements ListFollowingJournalUseCase, ListEventJournalUseCase {

    private static final Duration RECENT = Duration.ofDays(30);
    private static final int MAX_FOLLOWING = 500;
    private static final int MAX_RECENT = 100;
    private static final int MAX_PER_EVENT = 50;

    private final JournalEntryRepository entries;
    private final SocialApi social;
    private final JournalAuthors authors;

    @Override
    public List<AuthoredJournalEntry> execute(UUID viewerId) {
        List<UserId> following = followedBy(viewerId);
        if (following.isEmpty()) return List.of();
        return authors.sign(entries.findRecentPublicWithMedia(following, Instant.now().minus(RECENT), UserId.of(viewerId), MAX_RECENT));
    }

    @Override
    public List<AuthoredJournalEntry> execute(UUID eventId, UUID viewerId) {
        return authors.sign(entries.findEventMedia(new EventId(eventId), followedBy(viewerId), UserId.of(viewerId), MAX_PER_EVENT));
    }

    private List<UserId> followedBy(UUID viewerId) {
        return social.findFollowing(viewerId, MAX_FOLLOWING).stream().map(UserId::of).toList();
    }
}
