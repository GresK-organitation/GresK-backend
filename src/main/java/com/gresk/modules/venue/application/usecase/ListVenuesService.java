package com.gresk.modules.venue.application.usecase;

import com.gresk.modules.venue.application.port.in.ListVenuesUseCase;
import com.gresk.modules.venue.application.query.ListVenuesQuery;
import com.gresk.modules.venue.domain.model.Venue;
import com.gresk.modules.venue.domain.port.out.VenueRepository;
import com.gresk.shared.domain.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListVenuesService implements ListVenuesUseCase {

    private final VenueRepository venues;

    @Override
    public PageResult<Venue> execute(ListVenuesQuery query) {
        return venues.search(query.text(), query.status(), query.page());
    }
}
