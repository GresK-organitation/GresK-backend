package com.gresk.modules.tastemaker.infrastructure.adapter;

import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.modules.promoter.domain.port.out.PromoterRepositoryPort;
import com.gresk.modules.tastemaker.domain.port.out.PromoterVerificationPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Consulta el módulo promoter para confirmar que una cuenta está
 * efectivamente registrada como promotor antes de darla de alta como
 * tastemaker de tipo PROMOTER. Vive en tastemaker (el consumidor), no en
 * promoter, para evitar dependencias inversas.
 */
@Component
@RequiredArgsConstructor
public class PromoterVerificationAdapter implements PromoterVerificationPort {

    private final PromoterRepositoryPort promoterRepositoryPort;

    @Override
    public boolean existsAsPromoter(UUID accountId) {
        return promoterRepositoryPort.findById(PromoterId.of(accountId)).isPresent();
    }
}
