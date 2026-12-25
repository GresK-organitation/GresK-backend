package com.gresk.modules.rider.domain.port.out;

import com.gresk.modules.rider.domain.model.Rider;

/** Pinta un rider en PDF. */
public interface RiderPdfRendererPort {

    /**
     * @param artistName {@code null} si no se sabe
     * @param logo       logo de la promotora en PNG o JPG, o {@code null}
     */
    byte[] render(Rider rider, String artistName, byte[] logo);
}
