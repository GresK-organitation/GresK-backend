package com.gresk.modules.artist.domain.port.out.epk;

import com.gresk.modules.artist.domain.model.epk.EpkShareLink;
import com.gresk.modules.artist.domain.model.epk.EpkShareLinkId;

import java.util.Optional;

/** Los enlaces públicos de descarga de los materiales. */
public interface EpkShareLinkRepository {

    EpkShareLink save(EpkShareLink link);

    Optional<EpkShareLink> findById(EpkShareLinkId id);

    /** Lo bloquea hasta que termina la transacción, para que dos descargas a la vez no se salten el máximo. */
    Optional<EpkShareLink> findByTokenForUpdate(String token);
}
