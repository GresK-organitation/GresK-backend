package com.gresk.modules.journal.application.usecase;

import com.gresk.modules.journal.domain.model.JournalEntry;
import com.gresk.modules.journal.domain.port.out.JournalEntryRepository;
import com.gresk.modules.social.api.SocialApi;
import com.gresk.modules.user.api.UserApi;
import com.gresk.modules.user.api.UserView;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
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

    private final SocialApi social;
    private final UserApi users;
    private final JournalEntryRepository journalEntryRepository;

    @Transactional(readOnly = true)
    public List<FollowingJournalEntry> execute(String currentUserId) {
        UserId me = UserId.from(currentUserId);

        List<UserId> followingIds = social.findFollowing(me.value(), MAX_FOLLOWING).stream().map(UserId::of).toList();
        if (followingIds.isEmpty()) return List.of();

        Instant since = Instant.now().minus(Duration.ofDays(DAYS));
        List<JournalEntry> entries =
                journalEntryRepository.findRecentPublicWithMedia(followingIds, since, me, MAX_ENTRIES);
        if (entries.isEmpty()) return List.of();

        List<UUID> authorIds = entries.stream().map(e -> e.getUserId().value()).distinct().toList();
        Map<UserId, String> names = users.findAll(authorIds).stream()
                .collect(Collectors.toMap(u -> UserId.of(u.id()), UserView::name));

        return entries.stream()
                .map(e -> new FollowingJournalEntry(e, names.get(e.getUserId())))
                .toList();
    }
}
