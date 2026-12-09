package com.gresk.modules.musicdna.infrastructure.web;

import com.gresk.modules.musicdna.domain.model.MusicDnaCard;
import com.gresk.shared.domain.port.out.ImageUrlResolverPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class MusicDnaCardResponseMapper {

    private final ImageUrlResolverPort imageUrlResolverPort;
    private final String               frontendPublicUrl;

    public MusicDnaCardResponseMapper(
            ImageUrlResolverPort imageUrlResolverPort,
            @Value("${gresk.frontend.public-url}") String frontendPublicUrl) {
        this.imageUrlResolverPort = imageUrlResolverPort;
        this.frontendPublicUrl = frontendPublicUrl;
    }

    public MusicDnaCardResponse toResponse(MusicDnaCard card) {
        String imageUrl = imageUrlResolverPort.resolveOrDefault(card.imageAssetId());
        String shareUrl = frontendPublicUrl + "/adn-musical/" + card.shareToken();
        return new MusicDnaCardResponse(card.shareToken(), imageUrl, shareUrl);
    }

    public PublicMusicDnaCardResponse toPublicResponse(MusicDnaCard card) {
        String imageUrl = imageUrlResolverPort.resolveOrDefault(card.imageAssetId());
        return new PublicMusicDnaCardResponse(imageUrl, card.summaryPhrase());
    }
}
