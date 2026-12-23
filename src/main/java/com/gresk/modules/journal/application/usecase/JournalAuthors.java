package com.gresk.modules.journal.application.usecase;

import com.gresk.modules.journal.application.dto.AuthoredJournalEntry;
import com.gresk.modules.journal.domain.model.JournalEntry;
import com.gresk.modules.user.api.UserApi;
import com.gresk.modules.user.api.UserView;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Los nombres de quienes escriben un grupo de entradas, en una sola consulta. */
@Component
@RequiredArgsConstructor
class JournalAuthors {

    private final UserApi users;

    Map<UserId, String> namesOf(Collection<JournalEntry> entries) {
        if (entries.isEmpty()) return Map.of();
        return users.findAll(entries.stream().map(entry -> entry.getUserId().value()).distinct().toList()).stream()
                .collect(Collectors.toMap(user -> UserId.of(user.id()), UserView::name));
    }

    List<AuthoredJournalEntry> sign(List<JournalEntry> entries) {
        Map<UserId, String> names = namesOf(entries);
        return entries.stream().map(entry -> new AuthoredJournalEntry(entry, names.get(entry.getUserId()))).toList();
    }
}
