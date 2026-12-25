package com.gresk.modules.email.infrastructure.adapter.gmail;

import com.google.api.services.gmail.model.History;
import com.google.api.services.gmail.model.HistoryMessageAdded;
import com.google.api.services.gmail.model.ListHistoryResponse;
import com.google.api.services.gmail.model.ListMessagesResponse;
import com.google.api.services.gmail.model.Message;
import com.google.api.services.gmail.model.WatchRequest;
import com.google.api.services.gmail.model.WatchResponse;
import com.gresk.modules.email.domain.exception.GmailHistoryExpiredException;
import com.gresk.modules.email.domain.model.valueobject.GmailTokens;
import com.gresk.modules.email.domain.model.valueobject.IncomingEmail;
import com.gresk.modules.email.domain.port.out.GmailMailboxPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigInteger;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class GmailMailboxAdapter implements GmailMailboxPort {

    private static final String ME = "me";
    private static final List<String> NEW_MESSAGES = List.of("messageAdded");

    private final GmailProperties properties;
    private final GmailClients clients;
    private final GmailCalls google;
    private final GmailMessageReader reader;

    @Override
    public Profile profile(GmailTokens tokens) {
        com.google.api.services.gmail.model.Profile profile = google.repeatable(() -> clients.forTokens(tokens).users().getProfile(ME).execute());
        return new Profile(profile.getEmailAddress(), toLong(profile.getHistoryId()));
    }

    @Override
    public Changes changesSince(GmailTokens tokens, long historyId) {
        Set<String> messageIds = new LinkedHashSet<>();
        Long reached = historyId;
        String pageToken = null;
        do {
            String page = pageToken;
            ListHistoryResponse response = google.repeatable(() -> clients.forTokens(tokens).users().history().list(ME)
                    .setStartHistoryId(BigInteger.valueOf(historyId)).setHistoryTypes(NEW_MESSAGES).setPageToken(page).execute(), () -> {
                throw new GmailHistoryExpiredException();
            });
            for (History change : orEmpty(response.getHistory())) {
                for (HistoryMessageAdded added : orEmpty(change.getMessagesAdded())) messageIds.add(added.getMessage().getId());
            }
            if (response.getHistoryId() != null) reached = response.getHistoryId().longValue();
            pageToken = response.getNextPageToken();
        } while (pageToken != null);
        return new Changes(List.copyOf(messageIds), reached);
    }

    @Override
    public List<String> recentMessageIds(GmailTokens tokens, int max) {
        ListMessagesResponse response = google.repeatable(() -> clients.forTokens(tokens).users().messages().list(ME).setMaxResults((long) max).execute());
        return orEmpty(response.getMessages()).stream().map(Message::getId).toList();
    }

    @Override
    public Optional<IncomingEmail> read(GmailTokens tokens, String messageId) {
        Optional<Message> message = google.repeatable(
                () -> Optional.of(clients.forTokens(tokens).users().messages().get(ME, messageId).setFormat("full").execute()), Optional::empty);
        return message.flatMap(reader::read);
    }

    @Override
    public byte[] download(GmailTokens tokens, String messageId, String attachmentId) {
        return google.repeatable(() -> clients.forTokens(tokens).users().messages().attachments().get(ME, messageId, attachmentId).execute()).decodeData();
    }

    @Override
    public Optional<Instant> watch(GmailTokens tokens) {
        if (properties.pubsubTopic().isBlank()) return Optional.empty();
        WatchResponse response = google.repeatable(() -> clients.forTokens(tokens).users()
                .watch(ME, new WatchRequest().setTopicName(properties.pubsubTopic())).execute());
        return Optional.ofNullable(response.getExpiration()).map(Instant::ofEpochMilli);
    }

    @Override
    public void stopWatch(GmailTokens tokens) {
        google.repeatable(() -> clients.forTokens(tokens).users().stop(ME).execute());
    }

    private static Long toLong(BigInteger number) {
        return number == null ? null : number.longValue();
    }

    private static <T> List<T> orEmpty(List<T> list) {
        return list == null ? List.of() : list;
    }
}
