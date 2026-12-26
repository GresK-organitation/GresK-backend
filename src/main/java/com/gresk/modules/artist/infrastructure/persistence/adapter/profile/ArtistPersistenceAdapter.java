package com.gresk.modules.artist.infrastructure.persistence.adapter.profile;

import com.gresk.modules.artist.domain.model.profile.Artist;
import com.gresk.modules.artist.domain.model.profile.ArtistContact;
import com.gresk.modules.artist.domain.port.out.profile.ArtistRepository;
import com.gresk.modules.artist.infrastructure.persistence.entity.profile.ArtistEntity;
import com.gresk.modules.artist.infrastructure.persistence.mapper.profile.ArtistEntityMapper;
import com.gresk.modules.artist.infrastructure.persistence.repository.profile.ArtistJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.infrastructure.persistence.LikePattern;
import com.gresk.shared.infrastructure.persistence.Pages;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ArtistPersistenceAdapter implements ArtistRepository {

    private static final Sort BY_NAME = Sort.by("name", "id");

    private final ArtistJpaRepository jpa;
    private final ArtistEntityMapper mapper;

    @Override
    @Transactional
    public Artist save(Artist artist) {
        ArtistEntity changed = mapper.toEntity(artist);
        ArtistEntity saved = jpa.findById(changed.getId()).orElseGet(() -> jpa.save(changed));
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Artist> findById(ArtistId id) {
        return jpa.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    @Transactional
    public Optional<Artist> findByIdForUpdate(ArtistId id) {
        return jpa.findByIdForUpdate(id.value()).map(mapper::toDomain);
    }

    @Override
    public Optional<Artist> findByIdAndPromoterId(ArtistId id, PromoterId promoterId) {
        return jpa.findByIdAndPromoterId(id.value(), promoterId.value()).map(mapper::toDomain);
    }

    @Override
    public List<Artist> findAllById(Collection<ArtistId> ids) {
        return jpa.findAllById(ids.stream().map(ArtistId::value).toList()).stream().map(mapper::toDomain).toList();
    }

    @Override
    public PageResult<Artist> findByPromoterId(PromoterId promoterId, PageQuery page) {
        return Pages.toResult(jpa.findByPromoterId(promoterId.value(), Pages.toPageable(page, BY_NAME)), page, mapper::toDomain);
    }

    @Override
    public boolean existsByIdAndPromoterId(ArtistId id, PromoterId promoterId) {
        return jpa.existsByIdAndPromoterId(id.value(), promoterId.value());
    }

    @Override
    public boolean existsByContactAndPromoterId(ArtistContact contact, PromoterId promoterId) {
        return jpa.existsByContactAndPromoterId(contact.value(), promoterId.value());
    }

    @Override
    public boolean existsOnSpotify(String spotifyArtistId, PromoterId promoterId) {
        return jpa.existsBySpotifyArtistIdAndPromoterId(spotifyArtistId, promoterId.value());
    }

    @Override
    public List<ArtistId> findIdsByName(String text, int limit) {
        return toIds(jpa.findIdsByName(text, Limit.of(limit)));
    }

    @Override
    public List<ArtistId> findAllIds() {
        return toIds(jpa.findAllIds());
    }

    @Override
    public List<ArtistId> findIdsOnSpotify() {
        return toIds(jpa.findIdsOnSpotify());
    }

    @Override
    @Transactional
    public void deleteById(ArtistId id) {
        jpa.deleteById(id.value());
    }

    private static List<ArtistId> toIds(List<UUID> ids) {
        return ids.stream().map(ArtistId::of).toList();
    }

    @Override
    public List<Artist> searchOwned(PromoterId promoterId, String text, int limit) {
        return jpa.searchOwned(promoterId.value(), LikePattern.contains(text), Limit.of(limit)).stream().map(mapper::toDomain).toList();
    }
}
