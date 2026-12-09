package com.gresk.modules.setlist.infrastructure.persistence;

import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.setlist.domain.model.Setlist;
import com.gresk.modules.setlist.domain.model.SetlistId;
import com.gresk.modules.setlist.domain.model.SetlistSong;
import com.gresk.modules.setlist.domain.model.SetlistSongId;
import com.gresk.modules.setlist.domain.model.SongTitle;
import com.gresk.modules.user.domain.model.UserId;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class SetlistMapper {

    public Setlist toDomain(SetlistEntity entity) {
        List<SetlistSong> songs = entity.getSongs().stream()
                .sorted(Comparator.comparingInt(SetlistSongEntity::getPosition))
                .map(this::toDomainSong)
                .toList();

        return Setlist.reconstitute(
                SetlistId.of(entity.getId()),
                new EventId(entity.getEventId()),
                entity.getCreatedAt(),
                songs,
                entity.getStatus(),
                entity.getUpdatedAt()
        );
    }

    public SetlistEntity toEntity(Setlist setlist) {
        SetlistEntity entity = SetlistEntity.builder()
                .id(setlist.getId().value())
                .eventId(setlist.getEventId().value())
                .status(setlist.getStatus())
                .createdAt(setlist.getCreatedAt())
                .updatedAt(setlist.getUpdatedAt())
                .build();

        List<SetlistSongEntity> songEntities = new ArrayList<>();
        for (SetlistSong song : setlist.getSongs()) {
            songEntities.add(toEntitySong(song, entity));
        }
        entity.setSongs(songEntities);

        return entity;
    }

    private SetlistSong toDomainSong(SetlistSongEntity e) {
        Set<UserId> upvotedBy = e.getUpvotedBy().stream()
                .map(UserId::of)
                .collect(Collectors.toSet());

        return new SetlistSong(
                SetlistSongId.of(e.getId()),
                SongTitle.reconstitute(e.getArtist(), e.getTrack()),
                e.getSpotifyTrackId(),
                UserId.of(e.getProposedBy()),
                e.getPosition(),
                upvotedBy
        );
    }

    private SetlistSongEntity toEntitySong(SetlistSong song, SetlistEntity setlist) {
        Set<UUID> upvotedByUuids = song.upvotedBy().stream()
                .map(UserId::value)
                .collect(Collectors.toSet());

        return SetlistSongEntity.builder()
                .id(song.id().value())
                .setlist(setlist)
                .artist(song.title().artist())
                .track(song.title().track())
                .spotifyTrackId(song.spotifyTrackId())
                .proposedBy(song.proposedBy().value())
                .position(song.position())
                .upvotedBy(upvotedByUuids)
                .build();
    }
}
