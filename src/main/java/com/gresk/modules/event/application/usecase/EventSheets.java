package com.gresk.modules.event.application.usecase;

import com.gresk.modules.event.application.command.EventSheet;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.Price;
import com.gresk.modules.event.domain.model.VenueSnapshot;
import com.gresk.modules.venue.api.VenueApi;
import com.gresk.modules.venue.api.VenueView;
import com.gresk.shared.domain.FileUpload;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.exception.ImageStorageException;
import com.gresk.shared.domain.id.VenueId;
import com.gresk.shared.domain.port.out.ImageStoragePort;
import com.gresk.shared.domain.valueobject.AssetId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.function.Function;

/** Copia una {@link EventSheet} a un evento, con su imagen y los datos actuales de la sala. */
@Slf4j
@Component
@RequiredArgsConstructor
class EventSheets {

    private static final String COVERS = "events/covers";
    private static final String DEFAULT_CURRENCY = "EUR";

    private final ImageStoragePort images;
    private final VenueApi venues;

    /**
     * Sube la portada, si la hay, y ejecuta {@code action} con su id. Un fallo del almacén no impide guardar el resto de la ficha:
     * {@code action} recibe {@code null}. Hay que llamarlo fuera de la transacción, que abre {@code action}.
     */
    <T> T withCover(FileUpload file, Function<AssetId, T> action) {
        if (file == null || file.isEmpty()) return action.apply(null);
        try {
            return images.uploadThen(file, COVERS, action);
        } catch (ImageStorageException e) {
            log.warn("No se ha podido subir la portada; el evento se guarda sin ella", e);
            return action.apply(null);
        }
    }

    void apply(EventSheet sheet, AssetId cover, Event event) {
        if (sheet.title() != null) event.rename(sheet.title());
        if (sheet.description() != null) event.describe(sheet.description());
        if (sheet.genres() != null) event.changeGenres(MusicGenre.parseAll(sheet.genres()));
        if (sheet.price() != null) event.changePrice(new Price(sheet.price(), currency(sheet, event)));
        if (sheet.totalCapacity() != null) event.changeTotalCapacity(sheet.totalCapacity());
        if (sheet.eventDate() != null) event.reschedule(sheet.eventDate());
        if (sheet.venueId() != null) event.moveTo(snapshot(sheet.venueId()));
        if (sheet.artistIds() != null) event.changeLineup(sheet.artistIds());
        if (cover != null) event.changeCover(cover);
    }

    private static String currency(EventSheet sheet, Event event) {
        if (sheet.currency() != null) return sheet.currency();
        return event.getPrice() != null ? event.getPrice().currency() : DEFAULT_CURRENCY;
    }

    private VenueSnapshot snapshot(UUID venueId) {
        VenueView venue = venues.get(venueId);
        return new VenueSnapshot(new VenueId(venue.id()), venue.name(), venue.street(), venue.city(), venue.country(),
                venue.latitude(), venue.longitude());
    }
}
