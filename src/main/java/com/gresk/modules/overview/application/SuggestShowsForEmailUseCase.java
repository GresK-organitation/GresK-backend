package com.gresk.modules.overview.application;

import com.gresk.modules.overview.domain.port.out.OverviewQueryPort;
import com.gresk.modules.overview.domain.service.ShowSuggestionScorer;
import com.gresk.modules.overview.domain.service.ShowSuggestionScorer.Suggestion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/** Propone producciones para un email sin vincular. Solo sugiere: la promotora confirma con un clic. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SuggestShowsForEmailUseCase {

    private final OverviewQueryPort query;

    public static class EmailNotFoundException extends RuntimeException {
        public EmailNotFoundException(UUID id) {
            super("Email no encontrado: " + id);
        }
    }

    public List<Suggestion> execute(UUID emailId, UUID promoterId) {
        var email = query.emailText(emailId, promoterId).orElseThrow(() -> new EmailNotFoundException(emailId));
        return ShowSuggestionScorer.suggest(email.subject(), email.bodyText(), email.fromName(),
                query.openShowCandidates(promoterId));
    }
}
