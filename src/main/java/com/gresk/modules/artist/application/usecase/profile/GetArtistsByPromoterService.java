package com.gresk.modules.artist.application.usecase.profile;

import com.gresk.modules.artist.application.port.in.profile.GetArtistsByPromoterUseCase;
import com.gresk.modules.artist.domain.model.profile.Artist;
import com.gresk.modules.artist.domain.port.out.profile.ArtistRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetArtistsByPromoterService implements GetArtistsByPromoterUseCase {

    private final ArtistRepository artistRepository;

    @Override
    public List<Artist> execute(String promoterId) {
        return artistRepository.findAllByPromoterId(PromoterId.of(promoterId));
    }
}
