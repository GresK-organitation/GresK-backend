package com.gresk.modules.artist.application.usecase.roster;

import com.gresk.modules.artist.application.command.roster.UpdateRosterMemberCommand;
import com.gresk.modules.artist.application.port.in.roster.UpdateRosterMemberUseCase;
import com.gresk.modules.artist.domain.exception.roster.RosterMemberNotFoundException;
import com.gresk.modules.artist.domain.model.roster.BillingDetails;
import com.gresk.modules.artist.domain.model.roster.ContactRole;
import com.gresk.modules.artist.domain.model.roster.RosterMember;
import com.gresk.modules.artist.domain.model.roster.RosterMemberId;
import com.gresk.modules.artist.domain.port.out.roster.RosterMemberRepository;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Email;
import com.gresk.shared.domain.valueobject.Name;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdateRosterMemberService implements UpdateRosterMemberUseCase {

    private final RosterMemberRepository rosterMemberRepository;

    @Override
    public RosterMember execute(UpdateRosterMemberCommand command) {
        PromoterId promoterId = PromoterId.of(command.promoterId());
        RosterMember member = rosterMemberRepository
                .findByIdAndPromoterId(RosterMemberId.of(command.rosterMemberId()), promoterId)
                .orElseThrow(() -> new RosterMemberNotFoundException(command.rosterMemberId()));

        member.updateContactInfo(
                Name.of(command.name()),
                ContactRole.valueOf(command.role()),
                command.phone(),
                command.email() != null && !command.email().isBlank() ? Email.of(command.email()) : null
        );
        member.updateBillingDetails(BillingDetails.of(command.billingLegalName(), command.billingTaxId(),
                command.billingAddress(), command.billingIban()));

        if (command.primary()) member.markAsPrimary(); else member.unmarkAsPrimary();
        if (command.active()) member.reactivate(); else member.deactivate();

        return rosterMemberRepository.save(member);
    }
}
