package com.gresk.modules.discovery.application.dto;

import com.gresk.modules.discovery.domain.model.nearby.LinkedTrack;
import com.gresk.modules.discovery.domain.model.nearby.NearbyEvent;

import java.util.List;

/**
 * Lo que hay cerca.
 *
 * @param filtersWereWidened no había nada en el radio pedido y se ha ampliado: la pantalla tiene que decirlo
 */
public record NearbyArtistsResult(List<NearbyArtist> results, boolean filtersWereWidened) {

    /** @param track {@code null} si no hay ninguna canción que se pueda escuchar */
    public record NearbyArtist(NearbyEvent event, LinkedTrack track) {}
}
