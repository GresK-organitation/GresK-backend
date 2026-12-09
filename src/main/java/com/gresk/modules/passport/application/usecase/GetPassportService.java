package com.gresk.modules.passport.application.usecase;

import com.gresk.modules.passport.application.dto.PassportView;
import com.gresk.modules.passport.domain.model.DigitalPassport;
import com.gresk.modules.passport.domain.port.out.CulturalBadgeRepositoryPort;
import com.gresk.modules.passport.domain.port.out.PassportRepositoryPort;
import com.gresk.modules.passport.domain.port.out.StampRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetPassportService {

    private final PassportRepositoryPort passportRepository;
    private final StampRepositoryPort stampRepository;
    private final CulturalBadgeRepositoryPort badgeRepository;

    public PassportView handle(UUID userId) {
        DigitalPassport passport = passportRepository.findByUserId(userId)
                .orElseGet(() -> DigitalPassport.createFor(userId));
        return new PassportView(passport, stampRepository.findActiveByUserId(userId), badgeRepository.findByUserId(userId));
    }
}
