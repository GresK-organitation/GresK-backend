package com.gresk.modules.passport.application.usecase;

import com.gresk.modules.passport.application.command.RevokeStampCommand;
import com.gresk.modules.passport.application.port.in.RevokeStampUseCase;
import com.gresk.modules.passport.domain.exception.StampNotFoundException;
import com.gresk.modules.passport.domain.model.RevocationReason;
import com.gresk.modules.passport.domain.model.Stamp;
import com.gresk.modules.passport.domain.port.out.StampRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** El nivel baja si ya no le llegan los sellos. Las insignias no se quitan. */
@Service
@RequiredArgsConstructor
@Transactional
public class RevokeStampService implements RevokeStampUseCase {

    private final StampRepository stamps;
    private final PassportLevels levels;

    @Override
    public void execute(RevokeStampCommand command) {
        Stamp stamp = stamps.findById(command.stampId()).orElseThrow(StampNotFoundException::new);
        levels.lock(stamp.getUserId());
        stamp.revoke(new RevocationReason(command.reasonCode(), command.detail()));
        stamps.save(stamp);
        levels.refresh(stamp.getUserId());
    }
}
