package com.gresk.modules.journal.application.usecase;

import com.gresk.modules.journal.domain.model.JournalEntry;
import com.gresk.modules.journal.domain.port.out.JournalEntryRepository;
import com.gresk.modules.social.api.SocialApi;
import com.gresk.shared.domain.id.UserId;
import com.gresk.support.FakeUsers;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ListEventJournalUseCaseTest {

    private final SocialApi social = mock(SocialApi.class);
    private final FakeUsers users = new FakeUsers();
    private final JournalEntryRepository entries = mock(JournalEntryRepository.class);
    private final ListEventJournalUseCase useCase = new ListEventJournalUseCase(social, users, entries);

    private final UserId me = UserId.of(users.add("Yo"));
    private final UserId friend = UserId.of(users.add("Lucía"));
    private final String event = UUID.randomUUID().toString();

    @Test
    void soloPideLasFotosDeQuienSigo() {
        JournalEntry entry = mock(JournalEntry.class);
        when(entry.getUserId()).thenReturn(friend);
        when(social.findFollowing(eq(me.value()), anyInt())).thenReturn(List.of(friend.value()));
        when(entries.findEventMedia(any(), eq(List.of(friend)), eq(me), anyInt())).thenReturn(List.of(entry));

        assertThat(useCase.execute(event, me.value().toString()))
                .singleElement().extracting(FollowingJournalEntry::authorName).isEqualTo("Lucía");
    }

    @Test
    void sinSeguirANadieSoloSalenLasMias() {
        useCase.execute(event, me.value().toString());

        verify(entries).findEventMedia(any(), eq(List.of(me)), eq(me), anyInt());
    }
}
