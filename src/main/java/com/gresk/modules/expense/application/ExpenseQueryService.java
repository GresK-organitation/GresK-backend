package com.gresk.modules.expense.application;

import com.gresk.modules.expense.domain.exception.ExpenseNotFoundException;
import com.gresk.modules.expense.domain.model.ContractFee;
import com.gresk.modules.expense.domain.model.ExpenseRecord;
import com.gresk.modules.expense.domain.model.ExpenseView;
import com.gresk.modules.expense.domain.port.out.ExpenseRepositoryPort;
import com.gresk.modules.expense.domain.port.out.ExpenseRepositoryPort.Production;
import com.gresk.modules.expense.domain.service.ExpenseCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExpenseQueryService {

    private final ExpenseRepositoryPort repository;

    public ExpenseRegister register(UUID showId, UUID promoterId) {
        return load(promoterId, showId).stream().findFirst()
                .orElseThrow(() -> new ExpenseNotFoundException("No encontramos esa producción."));
    }

    /** Registro de cada producción de la promotora, para la vista general de Finanzas. */
    public List<ExpenseRegister> all(UUID promoterId) {
        return load(promoterId, null);
    }

    /** Registro de la producción que vende ese evento, si la promotora tiene una. */
    public Optional<ExpenseRegister> ofEvent(UUID eventId, UUID promoterId) {
        return repository.showOfEvent(eventId, promoterId).map(showId -> register(showId, promoterId));
    }

    private List<ExpenseRegister> load(UUID promoterId, UUID showId) {
        List<Production> productions = repository.productions(promoterId, showId);
        if (productions.isEmpty()) return List.of();

        LocalDate today = LocalDate.now();
        Map<String, String> ibans = repository.rememberedIbans(promoterId);
        Map<UUID, List<ContractFee>> fees = repository.contractFees(promoterId, showId).stream()
                .collect(Collectors.groupingBy(ContractFee::showId));
        Map<UUID, ExpenseRecord> extras = new HashMap<>();
        Map<UUID, List<ExpenseRecord>> manual = new HashMap<>();
        for (ExpenseRecord r : repository.records(promoterId, showId)) {
            if (r.contractId() != null) extras.put(r.contractId(), r);
            else manual.computeIfAbsent(r.showId(), k -> new ArrayList<>()).add(r);
        }

        return productions.stream().map(p -> {
            List<ExpenseView> rows = new ArrayList<>();
            for (ContractFee fee : fees.getOrDefault(p.id(), List.of())) {
                rows.add(ExpenseCalculator.artist(fee, extras.get(fee.contractId()), iban(ibans, fee.artistName()), today));
            }
            for (ExpenseRecord r : manual.getOrDefault(p.id(), List.of())) {
                rows.add(ExpenseCalculator.manual(r, p.grossBoxOffice(), iban(ibans, r.beneficiary()), today));
            }
            return new ExpenseRegister(p, ExpenseView.Totals.of(rows), rows);
        }).toList();
    }

    private static String iban(Map<String, String> ibans, String who) {
        return who == null ? null : ibans.get(who.toLowerCase());
    }
}
