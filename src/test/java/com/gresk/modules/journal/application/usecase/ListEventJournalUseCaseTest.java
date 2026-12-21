package com.gresk.modules.journal.application.usecase;

import com.gresk.modules.journal.domain.model.JournalEntry;
import com.gresk.modules.journal.domain.port.out.JournalEntryRepository;
import com.gresk.modules.social.domain.model.UserSummary;
import com.gresk.modules.social.domain.port.out.UserDirectoryPort;
import com.gresk.modules.social.domain.port.out.UserFollowRepository;
import com.gresk.modules.user.domain.model.UserId;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class ListEventJournalUseCaseTest {

    private final UserFollowRepository follows = mock(UserFollowRepository.class);
    private final UserDirectoryPort users = mock(UserDirectoryPort.class);
    private final JournalEntryRepository entries = mock(JournalEntryRepository.class);
    private final ListEventJournalUseCase useCase = new ListEventJournalUseCase(follows, users, entries);

    private final UserId me = UserId.of(UUID.randomUUID());
    private final UserId friend = UserId.of(UUID.randomUUID());
    private final String event = UUID.randomUUID().toString();

    @Test
    void soloPideLasFotosDeQuienSigo() {
        JournalEntry entry = mock(JournalEntry.class);
        when(entry.getUserId()).thenReturn(friend);
        when(follows.findFollowingIds(eq(me), any())).thenReturn(List.of(friend));
        when(entries.findEventMedia(any(), eq(List.of(friend)), eq(me), anyInt())).thenReturn(List.of(entry));
        when(users.findSummaries(List.of(friend))).thenReturn(List.of(new UserSummary(friend, "Lucía", null, null)));

        assertThat(useCase.execute(event, me.value().toString()))
                .singleElement().extracting(FollowingJournalEntry::authorName).isEqualTo("Lucía");
    }

    @Test
    void sinSeguirANadieSoloSalenLasMias() {
        when(follows.findFollowingIds(eq(me), any())).thenReturn(List.of());

        useCase.execute(event, me.value().toString());

        verify(entries).findEventMedia(any(), eq(List.of(me)), eq(me), anyInt());
    }
}
