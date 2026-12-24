package com.gresk.modules.email.domain.port.out;

import com.gresk.modules.email.domain.model.EmailEntityRecord;
import com.gresk.shared.domain.id.PromoterId;

import java.util.List;
import java.util.UUID;

public interface EmailEntityRecordRepository {

    void saveAll(List<EmailEntityRecord> records);

    /** Los datos encontrados en los correos de un evento, del correo más antiguo al más reciente. */
    List<EmailEntityRecord> findByEvent(UUID eventId, PromoterId promoterId);
}
