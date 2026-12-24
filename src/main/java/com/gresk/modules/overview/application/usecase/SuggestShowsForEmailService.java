package com.gresk.modules.overview.application.usecase;

import com.gresk.modules.email.api.EmailDirectoryApi;
import com.gresk.modules.email.api.EmailTextView;
import com.gresk.modules.overview.application.port.in.SuggestShowsForEmailUseCase;
import com.gresk.modules.overview.domain.service.ShowSuggestionScorer;
import com.gresk.modules.overview.domain.service.ShowSuggestionScorer.Candidate;
import com.gresk.modules.overview.domain.service.ShowSuggestionScorer.Suggestion;
import com.gresk.modules.show.api.ShowDirectoryApi;
import com.gresk.modules.show.api.ShowSummaryView;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SuggestShowsForEmailService implements SuggestShowsForEmailUseCase {

    private static final int MAX_CANDIDATES = 200;

    private final EmailDirectoryApi emails;
    private final ShowDirectoryApi shows;
    private final LineUps lineUps;

    @Override
    public List<Suggestion> execute(UUID emailId, UUID promoterId) {
        EmailTextView email = emails.getText(emailId, promoterId);
        List<ShowSummaryView> open = shows.findOpen(promoterId, MAX_CANDIDATES);
        Map<UUID, List<String>> artists = lineUps.namesByEvent(open.stream().map(ShowSummaryView::eventId));
        return ShowSuggestionScorer.suggest(email.subject(), email.body(), email.fromName(), open.stream()
                .map(show -> new Candidate(show.id(), show.name(), show.venueName(),
                        show.eventId() == null ? List.of() : artists.getOrDefault(show.eventId(), List.of()))).toList());
    }
}
