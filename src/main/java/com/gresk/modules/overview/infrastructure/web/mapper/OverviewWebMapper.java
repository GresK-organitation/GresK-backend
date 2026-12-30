package com.gresk.modules.overview.infrastructure.web.mapper;

import com.gresk.modules.contract.api.ContractSummaryView;
import com.gresk.modules.email.api.EmailSummaryView;
import com.gresk.modules.overview.domain.model.SearchResults;
import com.gresk.modules.overview.domain.model.ShowOverview;
import com.gresk.modules.overview.domain.model.UnassignedQueue;
import com.gresk.modules.overview.domain.service.ShowSuggestionScorer;
import com.gresk.modules.overview.infrastructure.web.dto.ContractSummaryResponse;
import com.gresk.modules.overview.infrastructure.web.dto.EmailSummaryResponse;
import com.gresk.modules.overview.infrastructure.web.dto.SearchResponse;
import com.gresk.modules.overview.infrastructure.web.dto.ShowOverviewResponse;
import com.gresk.modules.overview.infrastructure.web.dto.ShowSuggestionResponse;
import com.gresk.modules.overview.infrastructure.web.dto.UnassignedResponse;
import com.gresk.modules.show.api.ShowSummaryView;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Function;

@Component
public class OverviewWebMapper {

    public ShowOverviewResponse toResponse(ShowOverview overview) {
        ShowSummaryView show = overview.show();
        return new ShowOverviewResponse(
                new ShowOverviewResponse.Show(show.id(), show.name(), show.status(), show.date(), show.venueName(), show.capacity(), show.venueId(),
                        show.eventId()),
                map(overview.contracts(), OverviewWebMapper::toResponse),
                map(overview.emails(), OverviewWebMapper::toResponse),
                map(overview.installments(), installment -> new ShowOverviewResponse.Installment(installment.id(), installment.contractId(), installment.purpose(),
                        installment.amount(), installment.currency(), installment.dueDate(), installment.status())),
                overview.rider() == null ? null : new ShowOverviewResponse.Rider(overview.rider().required(), overview.rider().pending()),
                map(overview.tasks(), task -> new ShowOverviewResponse.Task(task.id(), task.title(), task.at())),
                overview.artists(),
                new ShowOverviewResponse.Readiness(overview.readiness().nextStatus(), map(overview.readiness().requirements(),
                        need -> new ShowOverviewResponse.Requirement(need.key(), need.label(), need.done(), need.required()))));
    }

    public UnassignedResponse toResponse(UnassignedQueue queue) {
        return new UnassignedResponse(map(queue.emails(), OverviewWebMapper::toResponse), map(queue.contracts(), OverviewWebMapper::toResponse),
                queue.emailCount(), queue.contractCount());
    }

    public SearchResponse toResponse(SearchResults results) {
        return new SearchResponse(hits(results.shows()), hits(results.artists()), hits(results.contracts()), hits(results.emails()));
    }

    public ShowSuggestionResponse toResponse(ShowSuggestionScorer.Suggestion suggestion) {
        return new ShowSuggestionResponse(suggestion.showId(), suggestion.name(), suggestion.score(), suggestion.confidence(), suggestion.reasons());
    }

    private static List<SearchResponse.Hit> hits(List<SearchResults.Hit> found) {
        return map(found, hit -> new SearchResponse.Hit(hit.id(), hit.title(), hit.detail()));
    }

    private static ContractSummaryResponse toResponse(ContractSummaryView contract) {
        return new ContractSummaryResponse(contract.id(), contract.referenceNumber(), contract.type(), contract.status(),
                contract.counterpartyName(), contract.fee(), contract.currency());
    }

    private static EmailSummaryResponse toResponse(EmailSummaryView email) {
        return new EmailSummaryResponse(email.id(), email.subject(), email.fromName(), email.fromAddress(), email.classification(),
                email.processingStatus(), email.receivedAt());
    }

    private static <T, R> List<R> map(List<T> values, Function<T, R> toResponse) {
        return values.stream().map(toResponse).toList();
    }
}
