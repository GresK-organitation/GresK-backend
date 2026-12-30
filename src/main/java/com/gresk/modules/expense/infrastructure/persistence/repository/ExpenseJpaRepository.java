package com.gresk.modules.expense.infrastructure.persistence.repository;

import com.gresk.modules.expense.infrastructure.persistence.entity.ExpenseEntity;
import com.gresk.modules.expense.infrastructure.persistence.repository.ExpenseJpaRepository.IbanRow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Las filas con {@code contractId} no son gastos apuntados: completan el caché de un contrato. */
public interface ExpenseJpaRepository extends JpaRepository<ExpenseEntity, UUID> {

    Optional<ExpenseEntity> findByIdAndPromoterIdAndContractIdIsNull(UUID id, UUID promoterId);

    @Query("""
            SELECT e FROM ExpenseEntity e WHERE e.showId = :showId AND e.promoterId = :promoterId AND e.contractId IS NULL
            ORDER BY e.createdAt, e.beneficiary, e.id""")
    List<ExpenseEntity> findByShow(@Param("showId") UUID showId, @Param("promoterId") UUID promoterId);

    @Query("SELECT e FROM ExpenseEntity e WHERE e.promoterId = :promoterId AND e.contractId IS NULL ORDER BY e.createdAt, e.beneficiary, e.id")
    List<ExpenseEntity> findByPromoter(@Param("promoterId") UUID promoterId);

    @Query("""
            SELECT COUNT(e) > 0 FROM ExpenseEntity e WHERE e.promoterId = :promoterId AND e.id <> :id AND e.contractId IS NULL
            AND LOWER(TRIM(e.beneficiary)) = LOWER(TRIM(:beneficiary)) AND LOWER(TRIM(e.invoiceNumber)) = LOWER(TRIM(:invoiceNumber))""")
    boolean existsOtherWithInvoice(@Param("id") UUID id, @Param("promoterId") UUID promoterId, @Param("beneficiary") String beneficiary,
                                   @Param("invoiceNumber") String invoiceNumber);

    List<ExpenseEntity> findByPromoterIdAndContractIdIsNotNull(UUID promoterId);

    /** El último que se tocó, primero. */
    @Query("SELECT e.beneficiary AS beneficiary, e.iban AS iban FROM ExpenseEntity e WHERE e.promoterId = :promoterId AND e.iban IS NOT NULL ORDER BY e.updatedAt DESC")
    List<IbanRow> findIbans(@Param("promoterId") UUID promoterId);

    interface IbanRow {
        String getBeneficiary();
        String getIban();
    }
}
