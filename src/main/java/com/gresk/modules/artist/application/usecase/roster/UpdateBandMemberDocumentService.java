package com.gresk.modules.artist.application.usecase.roster;

import com.gresk.modules.artist.application.command.roster.UpdateBandMemberDocumentCommand;
import com.gresk.modules.artist.application.port.in.roster.UpdateBandMemberDocumentUseCase;
import com.gresk.modules.artist.domain.exception.roster.BandMemberNotFoundException;
import com.gresk.modules.artist.domain.model.roster.BandMember;
import com.gresk.modules.artist.domain.model.roster.BandMemberId;
import com.gresk.modules.artist.domain.port.out.roster.BandMemberRepository;
import com.gresk.shared.domain.valueobject.IdentityDocument;
import com.gresk.shared.domain.valueobject.IdentityDocumentType;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateBandMemberDocumentService implements UpdateBandMemberDocumentUseCase {

    private final BandMemberRepository bandMemberRepository;

    @Override
    public BandMember execute(UpdateBandMemberDocumentCommand command) {
        BandMember member = bandMemberRepository
                .findByIdAndPromoterId(BandMemberId.of(command.bandMemberId()), PromoterId.of(command.promoterId()))
                .orElseThrow(() -> new BandMemberNotFoundException(command.bandMemberId()));

        member.addOrRenewDocument(IdentityDocument.of(
                IdentityDocumentType.valueOf(command.documentType()),
                command.documentNumber(),
                command.issuingCountry(),
                command.expiryDate()
        ));

        return bandMemberRepository.save(member);
    }
}
