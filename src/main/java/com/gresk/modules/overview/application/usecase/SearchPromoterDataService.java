package com.gresk.modules.overview.application.usecase;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.contract.api.ContractDirectoryApi;
import com.gresk.modules.email.api.EmailDirectoryApi;
import com.gresk.modules.overview.application.port.in.SearchPromoterDataUseCase;
import com.gresk.modules.overview.domain.model.SearchResults;
import com.gresk.modules.overview.domain.model.SearchResults.Hit;
import com.gresk.modules.show.api.ShowDirectoryApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SearchPromoterDataService implements SearchPromoterDataUseCase {

    private static final int MIN_LENGTH = 2;
    private static final int LIMIT = 5;

    private final ShowDirectoryApi shows;
    private final ArtistApi artists;
    private final ContractDirectoryApi contracts;
    private final EmailDirectoryApi emails;

    @Override
    public SearchResults execute(UUID promoterId, String text) {
        String query = text.strip();
        if (query.length() < MIN_LENGTH) return SearchResults.NONE;
        return new SearchResults(
                shows.search(promoterId, query, LIMIT).stream().map(show -> new Hit(show.id(), show.name(), show.venueName())).toList(),
                artists.searchOwned(promoterId, query, LIMIT).stream().map(artist -> new Hit(artist.id(), artist.name(), artist.origin())).toList(),
                contracts.search(promoterId, query, LIMIT).stream()
                        .map(contract -> new Hit(contract.id(), contract.referenceNumber(), contract.counterpartyName())).toList(),
                emails.search(promoterId, query, LIMIT).stream()
                        .map(email -> new Hit(email.id(), email.subject(), email.fromName() != null ? email.fromName() : email.fromAddress())).toList());
    }
}
