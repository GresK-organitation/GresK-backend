package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.port.in.HandleGmailNotificationUseCase;
import com.gresk.modules.email.domain.model.GmailAccount;
import com.gresk.modules.email.domain.port.out.GmailAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
class HandleGmailNotificationService implements HandleGmailNotificationUseCase {

    private final GmailAccountRepository accounts;
    private final GmailAccounts connected;
    private final GmailSyncLauncher launcher;

    @Override
    public void execute(String gmailAddress, long historyId) {
        List<GmailAccount> owners = accounts.findByAddress(gmailAddress);
        if (owners.isEmpty()) log.warn("Aviso de Gmail para un buzón que no está conectado");
        for (GmailAccount owner : owners) {
            if (!owner.canSync()) continue;
            boolean[] unread = new boolean[1];
            connected.change(owner.getPromoterId(), account -> unread[0] = account.notify(historyId));
            if (unread[0]) launcher.launch(owner.getPromoterId());
        }
    }
}
