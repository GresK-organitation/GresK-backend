package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.port.in.ChooseGmailLabelUseCase;
import com.gresk.modules.email.application.port.in.ListGmailLabelsUseCase;
import com.gresk.modules.email.domain.exception.GmailNotConnectedException;
import com.gresk.modules.email.domain.model.GmailAccount;
import com.gresk.modules.email.domain.model.valueobject.MailLabel;
import com.gresk.shared.domain.exception.ValidationException;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
class ChooseGmailLabelService implements ChooseGmailLabelUseCase {

    private final ListGmailLabelsUseCase labels;
    private final GmailAccounts accounts;

    @Override
    public GmailAccount execute(UUID promoterId, String labelId) {
        MailLabel chosen = labels.execute(promoterId).stream().filter(label -> label.id().equals(labelId)).findFirst()
                .orElseThrow(() -> new ValidationException("GMAIL_LABEL_NOT_FOUND", "Esa etiqueta ya no está en tu Gmail. Elige otra."));
        return accounts.change(PromoterId.of(promoterId), account -> account.readOnly(chosen)).orElseThrow(GmailNotConnectedException::missing);
    }
}
