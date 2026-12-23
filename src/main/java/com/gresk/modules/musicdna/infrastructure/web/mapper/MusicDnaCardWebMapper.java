package com.gresk.modules.musicdna.infrastructure.web.mapper;

import com.gresk.modules.musicdna.domain.model.MusicDnaCard;
import com.gresk.modules.musicdna.infrastructure.web.dto.MusicDnaCardResponse;
import com.gresk.modules.musicdna.infrastructure.web.dto.SharedMusicDnaCardResponse;
import com.gresk.shared.domain.port.out.ImageUrlResolverPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class MusicDnaCardWebMapper {

    private final ImageUrlResolverPort images;
    private final String frontendUrl;

    public MusicDnaCardWebMapper(ImageUrlResolverPort images, @Value("${gresk.frontend.public-url}") String frontendUrl) {
        this.images = images;
        this.frontendUrl = frontendUrl;
    }

    public MusicDnaCardResponse toResponse(MusicDnaCard card) {
        return new MusicDnaCardResponse(card.shareToken(), images.resolveOrDefault(card.imageAssetId()),
                frontendUrl + "/adn-musical/" + card.shareToken());
    }

    public SharedMusicDnaCardResponse toSharedResponse(MusicDnaCard card) {
        return new SharedMusicDnaCardResponse(images.resolveOrDefault(card.imageAssetId()), card.summaryPhrase());
    }
}
