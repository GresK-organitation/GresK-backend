package com.gresk.modules.tastemaker.domain.port.out;

import java.util.UUID;

/**
 * Consulta de solo lectura hacia el módulo promoter — vive aquí (en el
 * consumidor) y no en promoter, para evitar dependencias inversas (mismo
 * criterio que discovery.CommunitySignalsQueryRepository).
 * <p>
 * Nota de dominio importante: en este repo {@code PromoterId} es, por
 * construcción, el mismo UUID que {@code AccountId} (ver
 * RegisterPromoterUseCase) — no hace falta ninguna tabla de mapeo, solo
 * confirmar que esa cuenta está efectivamente registrada como promotor
 * antes de dar de alta un tastemaker de tipo PROMOTER.
 */
public interface PromoterVerificationPort {
    boolean existsAsPromoter(UUID accountId);
}
