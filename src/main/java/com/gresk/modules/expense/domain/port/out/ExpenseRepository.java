package com.gresk.modules.expense.domain.port.out;

import com.gresk.modules.expense.domain.model.Expense;
import com.gresk.modules.expense.domain.model.ExpenseId;
import com.gresk.modules.expense.domain.model.valueobject.ArtistFeeExtras;
import com.gresk.shared.domain.id.PromoterId;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Los gastos apuntados y lo que se completa de los cachés. Siempre acotado a su promotora. */
public interface ExpenseRepository {

    Expense save(Expense expense);

    Optional<Expense> findByIdAndPromoterId(ExpenseId id, PromoterId promoterId);

    /** El que se apuntó antes, primero. */
    List<Expense> findByShow(UUID showId, PromoterId promoterId);

    /** Los de todas sus producciones, el que se apuntó antes primero. */
    List<Expense> findByPromoter(PromoterId promoterId);

    /** Si otro gasto, de cualquier producción, tiene ese número de factura y ese beneficiario, sin mirar mayúsculas. */
    boolean existsOtherWithInvoice(ExpenseId id, PromoterId promoterId, String beneficiary, String invoiceNumber);

    void delete(Expense expense);

    ArtistFeeExtras save(ArtistFeeExtras extras);

    /** Por contrato. */
    Map<UUID, ArtistFeeExtras> findExtras(PromoterId promoterId);

    /** El último IBAN que usó la promotora con cada beneficiario, con su nombre en minúsculas. */
    Map<String, String> findLatestIbans(PromoterId promoterId);
}
