package com.gresk.modules.artist.application.usecase.roster;

import com.gresk.modules.artist.application.command.roster.AddRosterMemberCommand;
import com.gresk.modules.artist.application.port.in.roster.AddRosterMemberUseCase;
import com.gresk.modules.artist.domain.model.roster.BillingDetails;
import com.gresk.modules.artist.domain.model.roster.ContactRole;
import com.gresk.modules.artist.domain.model.roster.RosterMember;
import com.gresk.modules.artist.domain.port.out.roster.RosterMemberRepository;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Email;
import com.gresk.shared.domain.valueobject.Name;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AddRosterMemberService implements AddRosterMemberUseCase {

    private final RosterMemberRepository rosterMemberRepository;

    @Override
    public RosterMember execute(AddRosterMemberCommand command) {
        RosterMember member = RosterMember.create(
                ArtistId.of(command.artistId()),
                PromoterId.of(command.promoterId()),
                Name.of(command.name()),
                ContactRole.valueOf(command.role()),
                command.phone(),
                command.email() != null && !command.email().isBlank() ? Email.of(command.email()) : null,
                BillingDetails.of(command.billingLegalName(), command.billingTaxId(),
                        command.billingAddress(), command.billingIban()),
                command.primary()
        );
        return rosterMemberRepository.save(member);
    }
}
