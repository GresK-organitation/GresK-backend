package com.gresk.modules.show.application.command;

import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.MusicGenre;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * La ficha de venta. El recinto no va aquí: es siempre el de la producción.
 *
 * @param coverImage {@code null} para no cambiar la que haya
 */
public record SetListingDraftCommand(UUID showId, UUID promoterId, Set<MusicGenre> genres, BigDecimal ticketPrice, String currency,
                                     Integer totalCapacity, String description, FileUpload coverImage, List<UUID> artistIds) {}
