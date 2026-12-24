package com.gresk.modules.rider.api;

import java.util.Optional;
import java.util.UUID;

/**
 * El logo que encabeza el PDF de un rider. Lo implementa {@code contract}, donde la promotora guarda sus logos: así
 * {@code rider} no depende de {@code contract}, que ya depende de él.
 */
public interface PromoterLogoProvider {

    /** Su logo en PNG o JPG; vacío si no ha elegido ninguno. */
    Optional<byte[]> findLogo(UUID promoterId);
}
