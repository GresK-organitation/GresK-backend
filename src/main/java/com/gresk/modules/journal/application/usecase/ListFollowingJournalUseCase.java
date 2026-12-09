package com.gresk.modules.journal.application.usecase;

import com.gresk.modules.journal.domain.model.JournalEntry;
import com.gresk.modules.journal.domain.port.out.JournalEntryRepository;
import com.gresk.modules.social.domain.model.UserSummary;
import com.gresk.modules.social.domain.port.out.UserDirectoryPort;
import com.gresk.modules.social.domain.port.out.UserFollowRepository;
import com.gresk.modules.user.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Fotos y vídeos del diario de las personas a las que sigue el usuario (follows aceptados),
 * publicados en los últimos {@value #DAYS} días. Alimenta las historias de Inicio.
 */
@Service
@RequiredArgsConstructor
public class ListFollowingJournalUseCase {

    static final int DAYS = 30;
    private static final int MAX_FOLLOWING = 500;
    private static final int MAX_ENTRIES = 100;

    private final UserFollowRepository   userFollowRepository;
    private final UserDirectoryPort      userDirectoryPort;
    private final JournalEntryRepository journalEntryRepository;

    @Transactional(readOnly = true)
    public List<FollowingJournalEntry> execute(String currentUserId) {
        UserId me = UserId.from(currentUserId);

        List<UserId> followingIds = userFollowRepository.findFollowingIds(me, PageRequest.of(0, MAX_FOLLOWING));
        if (followingIds.isEmpty()) return List.of();

        Instant since = Instant.now().minus(Duration.ofDays(DAYS));
        List<JournalEntry> entries =
                journalEntryRepository.findRecentPublicWithMedia(followingIds, since, me, MAX_ENTRIES);
        if (entries.isEmpty()) return List.of();

        List<UserId> authorIds = entries.stream().map(JournalEntry::getUserId).distinct().toList();
        Map<UserId, String> names = userDirectoryPort.findSummaries(authorIds).stream()
                .collect(Collectors.toMap(UserSummary::id, UserSummary::name, (a, b) -> a));

        return entries.stream()
                .map(e -> new FollowingJournalEntry(e, names.get(e.getUserId())))
                .toList();
    }
}
