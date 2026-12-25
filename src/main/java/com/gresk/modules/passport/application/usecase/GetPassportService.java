package com.gresk.modules.passport.application.usecase;

import com.gresk.modules.passport.application.dto.PassportDetails;
import com.gresk.modules.passport.application.port.in.GetPassportUseCase;
import com.gresk.modules.passport.domain.model.DigitalPassport;
import com.gresk.modules.passport.domain.port.out.BadgeRepository;
import com.gresk.modules.passport.domain.port.out.PassportRepository;
import com.gresk.modules.passport.domain.port.out.StampRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetPassportService implements GetPassportUseCase {

    private final PassportRepository passports;
    private final StampRepository stamps;
    private final BadgeRepository badges;

    @Override
    public PassportDetails execute(UUID userId) {
        return new PassportDetails(passports.findByUser(userId).orElseGet(() -> DigitalPassport.createFor(userId)), stamps.findActive(userId),
                badges.findByUser(userId));
    }
}
