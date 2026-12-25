package com.gresk.modules.artist.application.usecase.profile;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.artist.api.ArtistView;
import com.gresk.modules.artist.api.OwnedArtistView;
import com.gresk.modules.artist.domain.exception.profile.ArtistNotFoundException;
import com.gresk.modules.artist.domain.model.profile.Artist;
import com.gresk.modules.artist.domain.port.out.profile.ArtistRepository;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.DoubleSupplier;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ArtistApiService implements ArtistApi {

    private final ArtistRepository artists;

    @Override
    public Optional<ArtistView> find(UUID artistId) {
        return artists.findById(ArtistId.of(artistId)).map(ArtistApiService::toView);
    }

    @Override
    public List<ArtistView> findAll(Collection<UUID> artistIds) {
        return artistIds.isEmpty() ? List.of()
                : artists.findAllById(artistIds.stream().map(ArtistId::of).toList()).stream().map(ArtistApiService::toView).toList();
    }

    @Override
    public Set<UUID> findIdsByName(String text, int limit) {
        return artists.findIdsByName(text, limit).stream().map(ArtistId::value).collect(Collectors.toSet());
    }

    @Override
    public boolean isOwnedBy(UUID artistId, UUID promoterId) {
        return artists.existsByIdAndPromoterId(ArtistId.of(artistId), PromoterId.of(promoterId));
    }

    @Override
    public void requireOwned(UUID artistId, UUID promoterId) {
        if (!isOwnedBy(artistId, promoterId)) throw new ArtistNotFoundException(ArtistId.of(artistId));
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void countEvent(Collection<UUID> artistIds) {
        // Siempre en el mismo orden: dos carteles con los mismos artistas no se bloquean entre sí.
        artistIds.stream().distinct().sorted().map(ArtistId::of).forEach(id -> artists.findByIdForUpdate(id).ifPresent(artist -> {
            artist.countEvent();
            artists.save(artist);
        }));
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void updateRating(UUID artistId, DoubleSupplier average) {
        artists.findByIdForUpdate(ArtistId.of(artistId)).ifPresent(artist -> {
            artist.changeRating(average.getAsDouble());
            artists.save(artist);
        });
    }

    private static ArtistView toView(Artist artist) {
        return new ArtistView(artist.getId().value(), artist.getName().value(), artist.getImageAssetId().isEmpty() ? null
                : artist.getImageAssetId().value());
    }

    @Override
    public List<OwnedArtistView> searchOwned(UUID promoterId, String text, int limit) {
        return artists.searchOwned(PromoterId.of(promoterId), text, limit).stream()
                .map(artist -> new OwnedArtistView(artist.getId().value(), artist.getName().value(), artist.getOrigin().value())).toList();
    }
}
