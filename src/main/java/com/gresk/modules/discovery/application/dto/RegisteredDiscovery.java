package com.gresk.modules.discovery.application.dto;

/** @param created {@code false} si ya lo había descubierto y solo se ha sumado la acción */
public record RegisteredDiscovery(UserDiscoveryView discovery, boolean created) {}
