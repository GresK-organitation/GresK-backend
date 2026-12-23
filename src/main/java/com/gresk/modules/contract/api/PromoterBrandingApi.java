package com.gresk.modules.contract.api;

import java.util.Optional;
import java.util.UUID;

/** La imagen de cada promotora en sus documentos. */
public interface PromoterBrandingApi {

    /** Su logo en PNG o JPG; vacío si no ha elegido ninguno. */
    Optional<byte[]> findLogo(UUID promoterId);
}
