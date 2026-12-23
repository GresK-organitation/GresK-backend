package com.gresk.modules.artist.application.usecase.epk;

import com.gresk.modules.artist.application.port.in.epk.RevokeEpkShareLinkUseCase;
import com.gresk.modules.artist.domain.exception.epk.EpkShareLinkNotFoundException;
import com.gresk.modules.artist.domain.exception.epk.EpkShareLinkNotOwnedException;
import com.gresk.modules.artist.domain.model.epk.EpkShareLink;
import com.gresk.modules.artist.domain.model.epk.EpkShareLinkId;
import com.gresk.modules.artist.domain.port.out.epk.EpkShareLinkRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class RevokeEpkShareLinkService implements RevokeEpkShareLinkUseCase {

    private final EpkShareLinkRepository shareLinkRepository;

    @Override
    public void execute(String shareLinkId, String promoterId) {
        EpkShareLink link = shareLinkRepository.findById(EpkShareLinkId.of(shareLinkId))
                .orElseThrow(() -> new EpkShareLinkNotFoundException(shareLinkId));
        if (!link.getPromoterId().equals(PromoterId.of(promoterId))) {
            throw new EpkShareLinkNotOwnedException();
        }
        link.revoke();
        shareLinkRepository.save(link);
    }
}
