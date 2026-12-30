package com.gresk.modules.promoter.application.usecase;

import com.gresk.modules.promoter.application.dto.PromoterProfile;
import com.gresk.modules.promoter.application.port.in.GetPromoterProfileUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetPromoterProfileService implements GetPromoterProfileUseCase {

    private final ActivePromoters promoters;
    private final PromoterProfileAssembler assembler;

    @Override
    public PromoterProfile execute(UUID promoterId) {
        return assembler.toProfile(promoters.get(promoterId));
    }
}
