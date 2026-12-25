package com.gresk.modules.artist.application.usecase.roster;

import com.gresk.modules.artist.application.command.roster.UpdateBandMemberDocumentCommand;
import com.gresk.modules.artist.application.port.in.roster.UpdateBandMemberDocumentUseCase;
import com.gresk.modules.artist.application.usecase.profile.OwnedArtists;
import com.gresk.modules.artist.domain.exception.roster.BandMemberNotFoundException;
import com.gresk.modules.artist.domain.model.roster.BandMember;
import com.gresk.modules.artist.domain.model.roster.BandMemberId;
import com.gresk.modules.artist.domain.port.out.roster.BandMemberRepository;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.valueobject.IdentityDocument;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateBandMemberDocumentService implements UpdateBandMemberDocumentUseCase {

    private final OwnedArtists artists;
    private final BandMemberRepository members;

    @Override
    public BandMember execute(UpdateBandMemberDocumentCommand command) {
        ArtistId artistId = artists.require(command.artistId(), command.promoterId());
        BandMemberId id = BandMemberId.of(command.bandMemberId());
        BandMember member = members.findById(id).filter(found -> found.getArtistId().equals(artistId))
                .orElseThrow(() -> new BandMemberNotFoundException(id));
        member.addOrRenewDocument(IdentityDocument.of(command.documentType(), command.documentNumber(), command.issuingCountry(),
                command.expiryDate()));
        return members.save(member);
    }
}
