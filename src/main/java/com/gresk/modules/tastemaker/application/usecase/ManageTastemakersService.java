package com.gresk.modules.tastemaker.application.usecase;

import com.gresk.modules.account.api.AccountApi;
import com.gresk.modules.promoter.api.PromoterApi;
import com.gresk.modules.tastemaker.application.command.InviteTastemakerCommand;
import com.gresk.modules.tastemaker.application.port.in.InviteTastemakerUseCase;
import com.gresk.modules.tastemaker.application.port.in.ListTastemakersUseCase;
import com.gresk.modules.tastemaker.application.port.in.RevokeTastemakerUseCase;
import com.gresk.modules.tastemaker.domain.exception.DuplicateTastemakerException;
import com.gresk.modules.tastemaker.domain.exception.InvalidTastemakerException;
import com.gresk.modules.tastemaker.domain.model.TastemakerProfile;
import com.gresk.modules.tastemaker.domain.model.TastemakerStatus;
import com.gresk.modules.tastemaker.domain.model.TastemakerType;
import com.gresk.modules.tastemaker.domain.port.out.TastemakerRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.AccountId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/** Los creadores entran solo por invitación: no hay alta por cuenta propia. */
@Service
@RequiredArgsConstructor
@Transactional
public class ManageTastemakersService implements InviteTastemakerUseCase, RevokeTastemakerUseCase, ListTastemakersUseCase {

    private final TastemakerRepository tastemakers;
    private final TastemakerAccess access;
    private final AccountApi accounts;
    private final PromoterApi promoters;

    @Override
    public TastemakerProfile execute(InviteTastemakerCommand command) {
        accounts.statusOf(command.accountId());   // falla si la cuenta no existe
        AccountId accountId = AccountId.of(command.accountId());
        if (tastemakers.findByAccount(accountId).isPresent()) throw new DuplicateTastemakerException();
        if (command.type() == TastemakerType.PROMOTER && !promoters.exists(command.accountId())) {
            throw new InvalidTastemakerException("La cuenta no está registrada como promotora");
        }
        return tastemakers.save(TastemakerProfile.invite(accountId, command.type(), command.displayName(), command.bio()));
    }

    @Override
    public void execute(UUID tastemakerId) {
        TastemakerProfile tastemaker = access.find(tastemakerId);
        tastemaker.revoke();
        tastemakers.save(tastemaker);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<TastemakerProfile> execute(TastemakerStatus status, PageQuery page) {
        return tastemakers.findByStatus(status, page);
    }
}
