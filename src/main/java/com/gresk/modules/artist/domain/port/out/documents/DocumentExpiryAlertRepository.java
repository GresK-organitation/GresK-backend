package com.gresk.modules.artist.domain.port.out.documents;

import com.gresk.modules.artist.domain.model.documents.DocumentExpiryAlert;
import com.gresk.modules.artist.domain.model.documents.DocumentExpiryAlertId;
import com.gresk.modules.artist.domain.model.roster.BandMemberId;
import com.gresk.shared.domain.valueobject.IdentityDocumentType;
import com.gresk.shared.domain.id.PromoterId;

import java.util.List;
import java.util.Optional;

public interface DocumentExpiryAlertRepository {
    DocumentExpiryAlert save(DocumentExpiryAlert alert);
    Optional<DocumentExpiryAlert> findById(DocumentExpiryAlertId id);
    List<DocumentExpiryAlert> findAllByPromoterId(PromoterId promoterId);
    /** Evita duplicar alertas: ¿ya existe una alerta sin leer para este documento? */
    boolean existsUnreadFor(BandMemberId bandMemberId, IdentityDocumentType documentType);
}
