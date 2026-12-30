package com.gresk.modules.artist.application.usecase.documents;

import com.gresk.modules.artist.application.dto.documents.DocumentExpiryAlertDetails;
import com.gresk.modules.artist.domain.model.documents.DocumentExpiryAlert;
import com.gresk.modules.artist.domain.model.profile.Artist;
import com.gresk.modules.artist.domain.model.roster.BandMember;
import com.gresk.modules.artist.domain.model.roster.BandMemberId;
import com.gresk.modules.artist.domain.port.out.profile.ArtistRepository;
import com.gresk.modules.artist.domain.port.out.roster.BandMemberRepository;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Añade a los avisos los nombres del artista y del músico, con una sola consulta de cada para toda la lista. */
@Component
@RequiredArgsConstructor
class AlertNames {

    private final ArtistRepository artists;
    private final BandMemberRepository members;

    DocumentExpiryAlertDetails of(DocumentExpiryAlert alert) {
        return of(List.of(alert)).getFirst();
    }

    List<DocumentExpiryAlertDetails> of(List<DocumentExpiryAlert> alerts) {
        Map<ArtistId, String> artistNames = artists.findAllById(alerts.stream().map(DocumentExpiryAlert::getArtistId).distinct().toList())
                .stream().collect(Collectors.toMap(Artist::getId, artist -> artist.getName().value()));
        Map<BandMemberId, String> memberNames = members.findAllById(alerts.stream().map(DocumentExpiryAlert::getBandMemberId).distinct()
                .toList()).stream().collect(Collectors.toMap(BandMember::getId, member -> member.getName().value()));
        return alerts.stream().map(alert -> new DocumentExpiryAlertDetails(alert, artistNames.get(alert.getArtistId()),
                memberNames.get(alert.getBandMemberId()))).toList();
    }
}
