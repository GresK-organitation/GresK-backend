package com.gresk.modules.contract.api;

import java.util.Optional;
import java.util.UUID;

/** Quién es cada promotora en sus documentos. Lo rellena ella en los datos de empresa de sus contratos. */
public interface CompanyProfileApi {

    /** Vacío si aún no los ha rellenado. */
    Optional<CompanyProfileView> find(UUID promoterId);
}
