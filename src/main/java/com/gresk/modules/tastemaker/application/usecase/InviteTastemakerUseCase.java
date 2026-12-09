package com.gresk.modules.tastemaker.application.usecase;

import com.gresk.modules.account.domain.model.AccountId;
import com.gresk.modules.tastemaker.application.command.InviteTastemakerCommand;
import com.gresk.modules.tastemaker.application.port.in.InviteTastemakerPort;
import com.gresk.modules.tastemaker.domain.exception.DuplicateTastemakerException;
import com.gresk.modules.tastemaker.domain.exception.InvalidTastemakerException;
import com.gresk.modules.tastemaker.domain.model.TastemakerProfile;
import com.gresk.modules.tastemaker.domain.model.TastemakerType;
import com.gresk.modules.tastemaker.domain.port.out.PromoterVerificationPort;
import com.gresk.modules.tastemaker.domain.port.out.TastemakerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Cohorte cerrada por invitación: solo un admin puede dar de alta un
 * tastemaker (ver TastemakerController, {@code @PreAuthorize("hasRole('ADMIN')")}),
 * y el perfil nace ya verificado — no hay flujo de auto-registro.
 */
@Service
@RequiredArgsConstructor
public class InviteTastemakerUseCase implements InviteTastemakerPort {

    private final TastemakerRepository tastemakerRepository;
    private final PromoterVerificationPort promoterVerificationPort;

    @Override
    @Transactional
    public TastemakerProfile execute(InviteTastemakerCommand command) {
        AccountId accountId = AccountId.of(UUID.fromString(command.accountId()));

        if (tastemakerRepository.existsByAccountId(accountId)) {
            throw new DuplicateTastemakerException("Esta cuenta ya tiene un perfil de tastemaker");
        }

        TastemakerType type = TastemakerType.valueOf(command.type());
        if (type == TastemakerType.PROMOTER && !promoterVerificationPort.existsAsPromoter(accountId.value())) {
            throw new InvalidTastemakerException("La cuenta no está registrada como promotor");
        }

        TastemakerProfile profile = TastemakerProfile.invite(accountId, type, command.displayName(), command.bio());
        return tastemakerRepository.save(profile);
    }
}
