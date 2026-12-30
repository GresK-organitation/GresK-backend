package com.gresk.modules.artist.application.usecase;

import com.gresk.modules.artist.domain.model.profile.Artist;
import com.gresk.modules.artist.domain.model.profile.ArtistContact;
import com.gresk.modules.artist.domain.port.out.profile.ArtistRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Artistas en memoria, por orden de alta. */
public class InMemoryArtists implements ArtistRepository {

    private final Map<ArtistId, Artist> stored = new LinkedHashMap<>();

    @Override
    public Artist save(Artist artist) {
        stored.put(artist.getId(), artist);
        return artist;
    }

    @Override
    public Optional<Artist> findById(ArtistId id) {
        return Optional.ofNullable(stored.get(id));
    }

    @Override
    public Optional<Artist> findByIdForUpdate(ArtistId id) {
        return findById(id);
    }

    @Override
    public Optional<Artist> findByIdAndPromoterId(ArtistId id, PromoterId promoterId) {
        return findById(id).filter(artist -> artist.getPromoterId().equals(promoterId));
    }

    @Override
    public List<Artist> findAllById(Collection<ArtistId> ids) {
        return stored.values().stream().filter(artist -> ids.contains(artist.getId())).toList();
    }

    @Override
    public PageResult<Artist> findByPromoterId(PromoterId promoterId, PageQuery page) {
        List<Artist> mine = stored.values().stream().filter(artist -> artist.getPromoterId().equals(promoterId)).toList();
        return new PageResult<>(mine.stream().skip(page.offset()).limit(page.size()).toList(), page, mine.size());
    }

    @Override
    public boolean existsByIdAndPromoterId(ArtistId id, PromoterId promoterId) {
        return findByIdAndPromoterId(id, promoterId).isPresent();
    }

    @Override
    public boolean existsByContactAndPromoterId(ArtistContact contact, PromoterId promoterId) {
        return stored.values().stream()
                .anyMatch(artist -> artist.getContact().equals(contact) && artist.getPromoterId().equals(promoterId));
    }

    @Override
    public boolean existsOnSpotify(String spotifyArtistId, PromoterId promoterId) {
        return stored.values().stream().anyMatch(artist -> spotifyArtistId.equals(artist.getSpotifyProfile().artistId())
                && artist.getPromoterId().equals(promoterId));
    }

    @Override
    public List<ArtistId> findIdsByName(String text, int limit) {
        return stored.values().stream().filter(artist -> artist.getName().value().toLowerCase().contains(text.toLowerCase()))
                .map(Artist::getId).limit(limit).toList();
    }

    @Override
    public List<Artist> searchOwned(PromoterId promoterId, String text, int limit) {
        return stored.values().stream().filter(artist -> artist.getPromoterId().equals(promoterId))
                .filter(artist -> artist.getName().value().toLowerCase().contains(text.toLowerCase())).limit(limit).toList();
    }

    @Override
    public List<ArtistId> findAllIds() {
        return List.copyOf(stored.keySet());
    }

    @Override
    public List<ArtistId> findIdsOnSpotify() {
        return stored.values().stream().filter(artist -> artist.getSpotifyProfile().isLinked()).map(Artist::getId).toList();
    }

    @Override
    public void deleteById(ArtistId id) {
        stored.remove(id);
    }
}
