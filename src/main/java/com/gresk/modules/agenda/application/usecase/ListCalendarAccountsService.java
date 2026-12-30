package com.gresk.modules.agenda.application.usecase;

import com.gresk.modules.agenda.application.port.in.ListCalendarAccountsUseCase;
import com.gresk.modules.agenda.domain.model.CalendarSyncAccount;
import com.gresk.modules.agenda.domain.port.out.CalendarSyncAccountRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListCalendarAccountsService implements ListCalendarAccountsUseCase {

    private final CalendarSyncAccountRepository accounts;

    @Override
    public List<CalendarSyncAccount> execute(UUID promoterId) {
        return accounts.findByPromoter(PromoterId.of(promoterId));
    }
}
