package com.gresk.modules.agenda.domain.port.out;

import com.gresk.modules.agenda.domain.model.CalendarSyncAccount;
import com.gresk.modules.agenda.domain.model.CalendarSyncAccountId;
import com.gresk.modules.agenda.domain.model.valueobject.CalendarProvider;
import com.gresk.shared.domain.id.PromoterId;

import java.util.List;
import java.util.Optional;

public interface CalendarSyncAccountRepository {

    CalendarSyncAccount save(CalendarSyncAccount account);

    Optional<CalendarSyncAccount> findById(CalendarSyncAccountId id);

    /** La bloquea hasta el final de la transacción: los cambios a la misma cuenta van uno detrás de otro. */
    Optional<CalendarSyncAccount> findByIdForUpdate(CalendarSyncAccountId id);

    /** Si hay varias de antes, la más reciente. */
    Optional<CalendarSyncAccount> findByPromoterAndProvider(PromoterId promoterId, CalendarProvider provider);

    /** Por fecha de conexión. */
    List<CalendarSyncAccount> findByPromoter(PromoterId promoterId);

    /** Las que hay que mantener al día, también las que fallaron la última vez. */
    List<CalendarSyncAccountId> findSyncable();

    Optional<CalendarSyncAccount> findByWatchChannel(CalendarProvider provider, String channelId);
}
