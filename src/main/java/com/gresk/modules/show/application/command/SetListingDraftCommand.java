package com.gresk.modules.show.application.command;

import com.gresk.shared.domain.MusicGenre;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 * La ficha de venta pública del formulario único de creación -- ver {@code SetListingDraftUseCase}.
 * El recinto del listado es siempre el del {@code VenueBooking} del show (si ya tiene uno elegido
 * vía {@code SelectVenueUseCase}) -- no se puede sobreescribir aquí con una dirección distinta,
 * porque el listado público representa el mismo recinto físico que el show confirmado.
 */
public record SetListingDraftCommand(
        String showId,
        String promoterId,
        Set<MusicGenre> genres,
        BigDecimal ticketPrice,
        String currency,
        Integer totalCapacity,
        String description,
        MultipartFile coverImageFile,
        List<String> artistIds
) {
}
