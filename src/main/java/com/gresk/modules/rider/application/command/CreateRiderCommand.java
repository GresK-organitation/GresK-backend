package com.gresk.modules.rider.application.command;

import com.gresk.modules.rider.domain.model.RiderTemplate;

import java.util.UUID;

/** @param template clave de una {@link RiderTemplate}; {@code null} o desconocida, para empezar en blanco */
public record CreateRiderCommand(UUID promoterId, UUID artistId, String name, String template) {}
