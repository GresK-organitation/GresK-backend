package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.application.usecase.GmailMessageImporter.Result;
import com.gresk.modules.email.domain.exception.GmailHistoryExpiredException;
import com.gresk.modules.email.domain.model.GmailAccount;
import com.gresk.modules.email.domain.model.valueobject.GmailSyncFailure;
import com.gresk.modules.email.domain.model.valueobject.GmailTokens;
import com.gresk.modules.email.domain.port.out.GmailMailboxPort;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** Trae lo nuevo de un buzón desde donde se quedó la última vez. */
@Slf4j
@Component
@RequiredArgsConstructor
class MailboxSync {

    /** Lo que se mira si Gmail ya no guarda el historial. */
    private static final int RECENT = 50;
    /** Vueltas seguidas si no paran de llegar avisos; lo que quede lo recoge la siguiente lectura periódica. */
    private static final int MAX_ROUNDS = 3;

    private final GmailAccounts accounts;
    private final GmailMailboxPort mailbox;
    private final GmailMessageImporter importer;

    /** No hace nada si ya se está sincronizando: quien lo hace verá el aviso al acabar. */
    void sync(PromoterId promoterId) {
        for (int round = 0; round < MAX_ROUNDS; round++) {
            boolean[] reserved = new boolean[1];
            Optional<GmailAccount> account = accounts.change(promoterId, found -> reserved[0] = found.startSync(Instant.now()));
            if (account.isEmpty() || !reserved[0]) return;
            Optional<GmailAccount> after = read(account.get());
            if (after.isEmpty() || after.get().getLastError() != null || !after.get().hasUnreadHistory()) return;
        }
    }

    private Optional<GmailAccount> read(GmailAccount account) {
        PromoterId promoterId = account.getPromoterId();
        try {
            GmailTokens tokens = accounts.freshTokens(account);
            Changes changes = changes(account, tokens);
            Result result = importer.importAll(promoterId, tokens, changes.messageIds());
            if (result.failed() > 0 && !changes.historyLost()) {
                return accounts.change(promoterId, current -> current.failSync(GmailSyncFailure.MESSAGES_PENDING));
            }
            log.info("Gmail de la promotora {}: {} mensajes leídos", promoterId, result.read());
            return accounts.change(promoterId, current -> current.finishSync(changes.historyId(), Instant.now()));
        } catch (RuntimeException e) {
            accounts.change(promoterId, current -> current.failSync(GmailSyncFailure.of(e)));
            throw e;
        }
    }

    private Changes changes(GmailAccount account, GmailTokens tokens) {
        // Sin etiqueta no se lee nada: solo se avanza, para no traer después lo que llegó antes de elegirla
        if (account.getLabel() == null) return new Changes(List.of(), mailbox.profile(tokens).historyId(), false);
        // Una cuenta antigua sin posición empieza en el primer aviso que recibe
        Long from = account.getLastHistoryId() != null ? account.getLastHistoryId() : account.getNotifiedHistoryId();
        if (from == null) return new Changes(List.of(), mailbox.profile(tokens).historyId(), false);
        try {
            GmailMailboxPort.Changes changes = mailbox.changesSince(tokens, from, account.getLabel().id());
            return new Changes(changes.messageIds(), changes.historyId(), false);
        } catch (GmailHistoryExpiredException e) {
            log.warn("Gmail ya no guarda el historial de la promotora {}: se leen los últimos {} mensajes", account.getPromoterId(), RECENT);
            Long current = mailbox.profile(tokens).historyId();
            return new Changes(mailbox.recentMessageIds(tokens, account.getLabel().id(), RECENT), current, true);
        }
    }

    /** Con el historial perdido no hay a dónde volver: la posición avanza aunque falle algún mensaje. */
    private record Changes(List<String> messageIds, Long historyId, boolean historyLost) {}
}
