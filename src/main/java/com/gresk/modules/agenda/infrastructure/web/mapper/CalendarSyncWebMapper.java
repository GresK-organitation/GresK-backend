package com.gresk.modules.agenda.infrastructure.web.mapper;

import com.gresk.modules.agenda.domain.model.CalendarSyncAccount;
import com.gresk.modules.agenda.domain.model.valueobject.SyncFailure;
import com.gresk.modules.agenda.infrastructure.web.dto.CalendarSyncAccountResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
@RequiredArgsConstructor
public class CalendarSyncWebMapper {

    private static final String ERROR_PREFIX = "CALENDAR_LAST_ERROR_";

    private final MessageSource messages;

    public CalendarSyncAccountResponse toResponse(CalendarSyncAccount account) {
        return new CalendarSyncAccountResponse(account.getId().value(), account.getProvider(), account.getExternalAccountEmail(),
                account.getStatus(), account.getLastSyncedAt(), errorText(account.getLastError()), account.getCreatedAt());
    }

    /** Las cuentas antiguas guardaban el error del proveedor tal cual: no se enseña. */
    private String errorText(String lastError) {
        if (lastError == null) return null;
        String fallback = ERROR_PREFIX + SyncFailure.UNEXPECTED;
        String key = Arrays.stream(SyncFailure.values()).anyMatch(failure -> failure.name().equals(lastError)) ? ERROR_PREFIX + lastError : fallback;
        return messages.getMessage(key, null, LocaleContextHolder.getLocale());
    }
}
