package com.gresk.modules.discovery.infrastructure.persistence.adapter;

import com.gresk.modules.discovery.domain.model.profile.CommunitySignals;
import com.gresk.modules.discovery.domain.port.out.CommunitySignalsPort;
import com.gresk.modules.discovery.infrastructure.persistence.repository.CommunitySignalsQueryRepository;
import com.gresk.modules.discovery.infrastructure.persistence.repository.CommunitySignalsRow;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CommunitySignalsPersistenceAdapter implements CommunitySignalsPort {

    private final CommunitySignalsQueryRepository queryRepository;

    @Override
    public CommunitySignals findSignals(ArtistId artistId) {
        CommunitySignalsRow row = queryRepository.findReviewSignals(artistId.value());
        long knownBy = queryRepository.countKnownBy(artistId.value());
        long reviewCount = row.getReviewCount() != null ? row.getReviewCount() : 0;
        long verifiedAttendees = row.getVerifiedAttendeesCount() != null ? row.getVerifiedAttendeesCount() : 0;
        return new CommunitySignals(reviewCount, verifiedAttendees, knownBy);
    }
}
