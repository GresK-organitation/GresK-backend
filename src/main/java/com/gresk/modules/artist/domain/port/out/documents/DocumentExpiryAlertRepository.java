package com.gresk.modules.artist.domain.port.out.documents;

import com.gresk.modules.artist.domain.model.documents.DocumentExpiryAlert;
import com.gresk.modules.artist.domain.model.documents.DocumentExpiryAlertId;
import com.gresk.modules.artist.domain.model.roster.BandMemberId;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.IdentityDocumentType;

import java.time.LocalDate;
import java.util.Optional;

/** Los avisos de documentos por caducar. */
public interface DocumentExpiryAlertRepository {

    DocumentExpiryAlert save(DocumentExpiryAlert alert);

    Optional<DocumentExpiryAlert> findByIdAndPromoterId(DocumentExpiryAlertId id, PromoterId promoterId);

    /** Primero los que están sin leer y, dentro de cada grupo, los que antes caducan. */
    PageResult<DocumentExpiryAlert> findByPromoterId(PromoterId promoterId, PageQuery page);

    /** Si ya se avisó de ese documento con esa fecha, se haya leído o no. Un documento renovado tiene otra fecha. */
    boolean existsFor(BandMemberId bandMemberId, IdentityDocumentType documentType, LocalDate expiryDate);
}
