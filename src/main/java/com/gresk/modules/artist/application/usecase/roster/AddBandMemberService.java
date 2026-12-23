package com.gresk.modules.artist.application.usecase.roster;

import com.gresk.modules.artist.application.command.roster.AddBandMemberCommand;
import com.gresk.modules.artist.application.port.in.roster.AddBandMemberUseCase;
import com.gresk.modules.artist.domain.model.roster.BandMember;
import com.gresk.modules.artist.domain.port.out.roster.BandMemberRepository;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Name;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AddBandMemberService implements AddBandMemberUseCase {

    private final BandMemberRepository bandMemberRepository;

    @Override
    public BandMember execute(AddBandMemberCommand command) {
        BandMember member = BandMember.create(
                ArtistId.of(command.artistId()),
                PromoterId.of(command.promoterId()),
                Name.of(command.name()),
                command.roleInBand()
        );
        return bandMemberRepository.save(member);
    }
}
