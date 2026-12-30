package com.gresk.modules.setlist.infrastructure.persistence.mapper;

import com.gresk.modules.setlist.domain.model.Setlist;
import com.gresk.modules.setlist.domain.model.SetlistId;
import com.gresk.modules.setlist.domain.model.SetlistSong;
import com.gresk.modules.setlist.domain.model.SetlistSongId;
import com.gresk.modules.setlist.domain.model.SongTitle;
import com.gresk.modules.setlist.infrastructure.persistence.entity.SetlistEntity;
import com.gresk.modules.setlist.infrastructure.persistence.entity.SetlistSongEntity;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.UserId;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class SetlistEntityMapper {

    public Setlist toDomain(SetlistEntity entity) {
        return Setlist.reconstitute(new SetlistId(entity.getId()), new EventId(entity.getEventId()), entity.getCreatedAt(),
                entity.getSongs().stream().map(SetlistEntityMapper::toDomain).toList(), entity.getStatus(), entity.getUpdatedAt());
    }

    /** Pasa a la entidad ya guardada lo que puede cambiar: el estado, las canciones nuevas y los votos. */
    public void update(SetlistEntity entity, Setlist setlist) {
        entity.update(setlist.getStatus(), setlist.getUpdatedAt());
        Map<UUID, SetlistSongEntity> saved = entity.getSongs().stream()
                .collect(Collectors.toMap(SetlistSongEntity::getId, Function.identity()));
        for (SetlistSong song : setlist.getSongs()) {
            SetlistSongEntity existing = saved.get(song.id().value());
            if (existing == null) entity.addSong(toEntity(song, entity));
            else existing.addUpvotes(votersOf(song));
        }
    }

    private static SetlistSong toDomain(SetlistSongEntity entity) {
        return new SetlistSong(new SetlistSongId(entity.getId()), new SongTitle(entity.getArtist(), entity.getTrack()),
                entity.getSpotifyTrackId(), UserId.of(entity.getProposedBy()), entity.getPosition(),
                entity.getUpvotedBy().stream().map(UserId::of).collect(Collectors.toSet()));
    }

    private static SetlistSongEntity toEntity(SetlistSong song, SetlistEntity setlist) {
        return SetlistSongEntity.builder()
                .id(song.id().value())
                .setlist(setlist)
                .artist(song.title().artist())
                .track(song.title().track())
                .spotifyTrackId(song.spotifyTrackId())
                .proposedBy(song.proposedBy().value())
                .position(song.position())
                .upvotedBy(votersOf(song))
                .build();
    }

    private static Set<UUID> votersOf(SetlistSong song) {
        return song.upvotedBy().stream().map(UserId::value).collect(Collectors.toCollection(HashSet::new));
    }
}
