package com.gresk.modules.rider.domain.port.out;

import com.gresk.modules.rider.domain.model.Rider;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.RiderId;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RiderRepository {

    Rider save(Rider rider);

    /** Sin comprobar de quién es: solo para el enlace público, que se comprueba con su token. */
    Optional<Rider> findById(RiderId id);

    /** Vacío si no existe o es de otra promotora. */
    Optional<Rider> findByIdAndPromoter(RiderId id, PromoterId promoterId);

    /** Con todos sus ítems. Los que no existan o sean de otra promotora no aparecen. */
    List<Rider> findAllByPromoter(Collection<RiderId> ids, PromoterId promoterId);

    /**
     * El último actualizado primero, archivados incluidos.
     *
     * @param artistId {@code null} para los de todos sus artistas
     */
    PageResult<Rider> findPage(PromoterId promoterId, ArtistId artistId, PageQuery page);

    /** El último actualizado de los que están listos y sin archivar. */
    Optional<Rider> findLatestPublished(ArtistId artistId, PromoterId promoterId);
}
