package com.gresk.modules.expense.infrastructure.persistence.adapter;

import com.gresk.modules.expense.domain.model.Expense;
import com.gresk.modules.expense.domain.model.ExpenseId;
import com.gresk.modules.expense.domain.model.valueobject.ArtistFeeExtras;
import com.gresk.modules.expense.domain.port.out.ExpenseRepository;
import com.gresk.modules.expense.infrastructure.persistence.entity.ExpenseEntity;
import com.gresk.modules.expense.infrastructure.persistence.mapper.ExpenseEntityMapper;
import com.gresk.modules.expense.infrastructure.persistence.repository.ExpenseJpaRepository;
import com.gresk.modules.expense.infrastructure.persistence.repository.ExpenseJpaRepository.IbanRow;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExpensePersistenceAdapter implements ExpenseRepository {

    private final ExpenseJpaRepository jpa;
    private final ExpenseEntityMapper mapper;

    @Override
    @Transactional
    public Expense save(Expense expense) {
        return mapper.toDomain(save(mapper.toEntity(expense, Instant.now())));
    }

    @Override
    @Transactional
    public ArtistFeeExtras save(ArtistFeeExtras extras) {
        return mapper.toExtras(save(mapper.toEntity(extras, Instant.now())));
    }

    @Override
    public Optional<Expense> findByIdAndPromoterId(ExpenseId id, PromoterId promoterId) {
        return jpa.findByIdAndPromoterIdAndContractIdIsNull(id.value(), promoterId.value()).map(mapper::toDomain);
    }

    @Override
    public List<Expense> findByShow(UUID showId, PromoterId promoterId) {
        return jpa.findByShow(showId, promoterId.value()).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Expense> findByPromoter(PromoterId promoterId) {
        return jpa.findByPromoter(promoterId.value()).stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean existsOtherWithInvoice(ExpenseId id, PromoterId promoterId, String beneficiary, String invoiceNumber) {
        return jpa.existsOtherWithInvoice(id.value(), promoterId.value(), beneficiary, invoiceNumber);
    }

    @Override
    @Transactional
    public void delete(Expense expense) {
        jpa.deleteById(expense.getId().value());
    }

    @Override
    public Map<UUID, ArtistFeeExtras> findExtras(PromoterId promoterId) {
        return jpa.findByPromoterIdAndContractIdIsNotNull(promoterId.value()).stream().map(mapper::toExtras)
                .collect(Collectors.toMap(ArtistFeeExtras::contractId, Function.identity()));
    }

    @Override
    public Map<String, String> findLatestIbans(PromoterId promoterId) {
        return jpa.findIbans(promoterId.value()).stream()
                .collect(Collectors.toMap(row -> row.getBeneficiary().toLowerCase(Locale.ROOT), IbanRow::getIban, (latest, older) -> latest));
    }

    private ExpenseEntity save(ExpenseEntity changed) {
        ExpenseEntity saved = jpa.findById(changed.getId()).orElseGet(() -> jpa.save(changed));
        if (saved != changed) saved.update(changed);
        return saved;
    }
}
