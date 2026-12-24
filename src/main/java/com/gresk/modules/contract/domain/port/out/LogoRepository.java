package com.gresk.modules.contract.domain.port.out;

import com.gresk.modules.contract.domain.model.valueobject.Logo;

import java.util.Optional;
import java.util.UUID;

public interface LogoRepository {

    void save(Logo logo);

    /** De cualquier promotora: un contrato compartido enseña su logo a quien no tiene cuenta. */
    Optional<Logo> findById(UUID logoId);
}
