package com.gresk.modules.discovery.domain.port.out;

/** Ubicación de un usuario tal como la conoce el módulo `user` — texto libre, sin geocodificar. */
public record UserLocation(String city, String countryCode) {
}
