package com.gresk.modules.email.application.usecase;

import com.gresk.modules.email.domain.model.EmailAttachment;
import com.gresk.modules.email.domain.model.EmailAttachmentId;
import com.gresk.modules.email.domain.model.EmailDraftReply;
import com.gresk.modules.email.domain.model.EmailDraftReplyId;
import com.gresk.modules.email.domain.model.EmailEntityRecord;
import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.modules.email.domain.model.EmailMessageId;
import com.gresk.modules.email.domain.model.EmailRiderVersion;
import com.gresk.modules.email.domain.model.EmailRiderVersionId;
import com.gresk.modules.email.domain.model.GmailAccount;
import com.gresk.modules.email.domain.model.ThreadNegotiation;
import com.gresk.modules.email.domain.model.valueobject.AiPolicy;
import com.gresk.modules.email.domain.model.valueobject.EmailLink;
import com.gresk.modules.email.domain.model.valueobject.EventEmailStats;
import com.gresk.modules.email.domain.model.valueobject.ShowDocument;
import com.gresk.modules.email.domain.port.out.AiEmailProcessorPort;
import com.gresk.modules.email.domain.port.out.AiUsageRepository;
import com.gresk.modules.email.domain.port.out.EmailAttachmentRepository;
import com.gresk.modules.email.domain.port.out.EmailDraftReplyRepository;
import com.gresk.modules.email.domain.port.out.EmailEntityRecordRepository;
import com.gresk.modules.email.domain.port.out.EmailMessageRepository;
import com.gresk.modules.email.domain.port.out.EmailRiderVersionRepository;
import com.gresk.modules.email.domain.port.out.EmailSenderPort;
import com.gresk.modules.email.domain.port.out.GmailAccountRepository;
import com.gresk.modules.email.domain.port.out.GmailAuthorizationPort;
import com.gresk.modules.email.domain.port.out.GmailMailboxPort;
import com.gresk.modules.email.domain.port.out.LocalEmailClassifierPort;
import com.gresk.modules.email.domain.port.out.MalwareScannerPort;
import com.gresk.modules.email.domain.port.out.NegotiationSummarizerPort;
import com.gresk.modules.email.domain.port.out.ThreadNegotiationRepository;
import com.gresk.modules.email.domain.service.AttachmentClassifier;
import com.gresk.modules.email.domain.service.AttachmentPolicy;
import com.gresk.modules.email.domain.service.DraftGenerationService;
import com.gresk.modules.email.domain.service.RuleBasedClassifier;
import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.show.api.ShowApi;
import com.gresk.shared.domain.LinkStatus;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.port.out.FileStoragePort;
import com.gresk.shared.domain.port.out.UserTurnPort;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.support.TransactionOperations;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Los repositorios y los servicios del módulo, en memoria, y los casos de uso montados sobre ellos como los monta Spring. */
class InMemoryEmail {

    static final AiPolicy POLICY = new AiPolicy(0.85, 3, 1000);

    final Emails emails = new Emails();
    final Drafts drafts = new Drafts();
    final Attachments attachments = new Attachments();
    final Accounts accounts = new Accounts();
    final Riders riders = new Riders();
    final Map<LocalDate, Long> tokensUsed = new HashMap<>();
    final List<EmailEntityRecord> entities = new ArrayList<>();
    final List<ThreadNegotiation> negotiations = new ArrayList<>();
    final List<Object> published = new ArrayList<>();
    final Map<String, byte[]> files = new HashMap<>();

    final AiEmailProcessorPort claude = mock(AiEmailProcessorPort.class);
    final LocalEmailClassifierPort ollama = mock(LocalEmailClassifierPort.class);
    final NegotiationSummarizerPort summarizer = mock(NegotiationSummarizerPort.class);
    final MalwareScannerPort antivirus = mock(MalwareScannerPort.class);
    final EmailSenderPort gmail = mock(EmailSenderPort.class);
    final GmailMailboxPort mailbox = mock(GmailMailboxPort.class);
    final GmailAuthorizationPort google = mock(GmailAuthorizationPort.class);
    final ShowApi shows = mock(ShowApi.class);
    final EventApi events = mock(EventApi.class);
    final UserTurnPort turns = (scope, user) -> { };
    final ApplicationEventPublisher publisher = published::add;
    final TransactionOperations transaction = TransactionOperations.withoutTransaction();

    final AiBudget budget = new AiBudget(usage(), POLICY);
    final RiderVersions riderVersions = new RiderVersions(riders, events, turns);
    final OwnedEmails ownedEmails = new OwnedEmails(emails, drafts, transaction);
    final OwnedAttachments ownedAttachments = new OwnedAttachments(attachments);
    final AttachmentPolicy attachmentPolicy = new AttachmentPolicy();
    final AttachmentScreening screening = new AttachmentScreening(attachmentPolicy, antivirus);
    final AttachmentStore attachmentStore = new AttachmentStore(attachments, storage(), attachmentPolicy, new AttachmentClassifier(), screening);
    final GmailAccounts gmailAccounts = new GmailAccounts(accounts, google, transaction);
    final PromoterMailbox promoterMailbox = new PromoterMailbox(gmailAccounts, gmail);
    final OutgoingReplies replies = new OutgoingReplies(promoterMailbox, screening, attachmentStore, emails, turns, publisher, transaction);
    final IngestEmailService ingest = new IngestEmailService(emails, turns, publisher);
    final GmailMessageImporter importer = new GmailMessageImporter(mailbox, ingest, attachments, attachmentStore);
    final GmailSyncLauncher launcher = new GmailSyncLauncher(new MailboxSync(gmailAccounts, mailbox, importer));
    final ProcessEmailService process = new ProcessEmailService(emails, records(), drafts, riderVersions, shows,
            new EmailAnalyzer(new RuleBasedClassifier(), ollama, claude, budget, POLICY), new DraftGenerationService(), POLICY, publisher, transaction);

    InMemoryEmail() {
        when(antivirus.scan(any())).thenReturn(MalwareScannerPort.ScanResult.ok());
        when(ollama.classify(any())).thenReturn(Optional.empty());
        when(gmail.send(any(), any(), any())).thenReturn(new EmailSenderPort.SentEmail("sent-1", "thread-1", "<sent-1@example.com>"));
    }

    private AiUsageRepository usage() {
        return new AiUsageRepository() {
            @Override
            public long tokensUsed(PromoterId promoterId, LocalDate day) {
                return tokensUsed.getOrDefault(day, 0L);
            }

            @Override
            public void add(PromoterId promoterId, LocalDate day, long tokens) {
                tokensUsed.merge(day, tokens, Long::sum);
            }
        };
    }

    private EmailEntityRecordRepository records() {
        return new EmailEntityRecordRepository() {
            @Override
            public void saveAll(List<EmailEntityRecord> records) {
                entities.addAll(records);
            }

            @Override
            public List<EmailEntityRecord> findByEvent(UUID eventId, PromoterId promoterId) {
                return entities;
            }
        };
    }

    ThreadNegotiationRepository negotiationRepository() {
        return new ThreadNegotiationRepository() {
            @Override
            public ThreadNegotiation save(ThreadNegotiation negotiation) {
                negotiations.remove(negotiation);
                negotiations.add(negotiation);
                return negotiation;
            }

            @Override
            public Optional<ThreadNegotiation> findByThread(PromoterId promoterId, String threadId) {
                return negotiations.stream().filter(negotiation -> negotiation.getThreadId().equals(threadId)).findFirst();
            }

            @Override
            public PageResult<ThreadNegotiation> findPageByShow(UUID showId, PromoterId promoterId, PageQuery page) {
                return page(negotiations, page);
            }
        };
    }

    private FileStoragePort storage() {
        FileStoragePort storage = mock(FileStoragePort.class);
        doAnswer(call -> files.put(call.getArgument(0), call.getArgument(1))).when(storage).put(any(), any(), any());
        doAnswer(call -> files.remove(call.<String>getArgument(0))).when(storage).delete(any());
        return storage;
    }

    private static <T> PageResult<T> page(List<T> all, PageQuery page) {
        return new PageResult<>(all.stream().skip((long) page.page() * page.size()).limit(page.size()).toList(), page, all.size());
    }

    static class Emails implements EmailMessageRepository {

        final Map<EmailMessageId, EmailMessage> all = new LinkedHashMap<>();

        EmailMessage only() {
            assertThat(all).hasSize(1);
            return all.values().iterator().next();
        }

        private Stream<EmailMessage> inThread(String threadId) {
            return all.values().stream().filter(email -> threadId.equals(email.getExternalThreadId())).sorted(Comparator.comparing(EmailMessage::getReceivedAt));
        }

        @Override
        public EmailMessage save(EmailMessage email) {
            all.put(email.getId(), email);
            return email;
        }

        @Override
        public Optional<EmailMessage> findById(EmailMessageId id) {
            return Optional.ofNullable(all.get(id));
        }

        @Override
        public Optional<EmailMessage> findByIdForUpdate(EmailMessageId id) {
            return findById(id);
        }

        @Override
        public Optional<EmailMessage> findByExternalId(PromoterId promoterId, String externalMessageId) {
            return all.values().stream().filter(email -> email.getExternalMessageId().equals(externalMessageId)).findFirst();
        }

        @Override
        public PageResult<EmailMessage> findPage(PromoterId promoterId, PageQuery page) {
            return page(List.copyOf(all.values()), page);
        }

        @Override
        public PageResult<EmailMessage> findPageByEvent(UUID eventId, PromoterId promoterId, PageQuery page) {
            return findPage(promoterId, page);
        }

        @Override
        public PageResult<EmailMessage> findThreadPage(PromoterId promoterId, String threadId, PageQuery page) {
            return page(inThread(threadId).toList(), page);
        }

        @Override
        public List<EmailMessage> findLatestInThread(PromoterId promoterId, String threadId, int limit) {
            List<EmailMessage> thread = inThread(threadId).toList();
            return thread.subList(Math.max(0, thread.size() - limit), thread.size());
        }

        @Override
        public Optional<EmailLink> findThreadLink(PromoterId promoterId, String threadId, Set<LinkStatus> statuses) {
            return inThread(threadId).map(EmailMessage::getLink).filter(link -> statuses.contains(link.status())).reduce((first, second) -> second);
        }

        @Override
        public void relinkThread(EmailMessage source, EmailLink previous) {
            inThread(source.getExternalThreadId()).filter(email -> email.getLink().isUnassigned() || email.getLink().equals(previous))
                    .forEach(email -> email.assignTo(source.getLink()));
        }

        @Override
        public EventEmailStats countByEvent(UUID eventId, PromoterId promoterId) {
            return new EventEmailStats(all.size(), null, Map.of());
        }

        @Override
        public List<EmailMessageId> findToProcess(Instant now, Instant stuckBefore, int limit) {
            return List.copyOf(all.keySet());
        }
    }

    static class Drafts implements EmailDraftReplyRepository {

        final Map<EmailDraftReplyId, EmailDraftReply> all = new LinkedHashMap<>();

        @Override
        public EmailDraftReply save(EmailDraftReply draft) {
            all.put(draft.getId(), draft);
            return draft;
        }

        @Override
        public Optional<EmailDraftReply> findById(EmailDraftReplyId id) {
            return Optional.ofNullable(all.get(id));
        }

        @Override
        public Optional<EmailDraftReply> findByIdForUpdate(EmailDraftReplyId id) {
            return findById(id);
        }

        @Override
        public PageResult<EmailDraftReply> findPendingPage(PromoterId promoterId, PageQuery page) {
            return page(List.copyOf(all.values()), page);
        }

        @Override
        public int countPendingByEvent(UUID eventId, PromoterId promoterId) {
            return all.size();
        }

        @Override
        public List<EmailDraftReplyId> findApprovedBefore(Instant limit) {
            return List.copyOf(all.keySet());
        }
    }

    static class Attachments implements EmailAttachmentRepository {

        final Map<EmailAttachmentId, EmailAttachment> all = new LinkedHashMap<>();
        boolean broken;

        EmailAttachment only() {
            assertThat(all).hasSize(1);
            return all.values().iterator().next();
        }

        @Override
        public EmailAttachment save(EmailAttachment attachment) {
            if (broken) throw new IllegalStateException("La base de datos no contesta");
            all.put(attachment.getId(), attachment);
            return attachment;
        }

        @Override
        public Optional<EmailAttachment> findById(EmailAttachmentId id) {
            return Optional.ofNullable(all.get(id));
        }

        @Override
        public List<EmailAttachment> findByEmail(EmailMessageId emailId) {
            return List.copyOf(all.values());
        }

        @Override
        public boolean exists(EmailMessageId emailId, String partId, String sha256) {
            return all.values().stream().filter(file -> file.getEmailId().equals(emailId))
                    .anyMatch(file -> file.getPartId().equals(partId) || file.getSha256().equals(sha256));
        }

        @Override
        public Optional<String> findNameInShow(EmailAttachmentId id, UUID showId, PromoterId promoterId) {
            return Optional.empty();
        }

        @Override
        public PageResult<ShowDocument> findPageByShow(UUID showId, PromoterId promoterId, PageQuery page) {
            return page(List.of(), page);
        }
    }

    static class Accounts implements GmailAccountRepository {

        final Map<PromoterId, GmailAccount> all = new HashMap<>();

        @Override
        public GmailAccount save(GmailAccount account) {
            all.put(account.getPromoterId(), account);
            return account;
        }

        @Override
        public Optional<GmailAccount> findByPromoterId(PromoterId promoterId) {
            return Optional.ofNullable(all.get(promoterId));
        }

        @Override
        public Optional<GmailAccount> findByPromoterIdForUpdate(PromoterId promoterId) {
            return findByPromoterId(promoterId);
        }

        @Override
        public List<GmailAccount> findByAddress(String gmailAddress) {
            return all.values().stream().filter(account -> account.isMailbox(gmailAddress)).toList();
        }

        @Override
        public List<GmailAccount> findActive() {
            return all.values().stream().filter(GmailAccount::canSync).toList();
        }

        @Override
        public void delete(PromoterId promoterId) {
            all.remove(promoterId);
        }
    }

    static class Riders implements EmailRiderVersionRepository {

        final List<EmailRiderVersion> all = new ArrayList<>();

        @Override
        public EmailRiderVersion save(EmailRiderVersion version) {
            all.remove(version);
            all.add(version);
            return version;
        }

        @Override
        public Optional<EmailRiderVersion> findById(EmailRiderVersionId id) {
            return all.stream().filter(version -> version.getId().equals(id)).findFirst();
        }

        @Override
        public Optional<EmailRiderVersion> findLatest(UUID eventId) {
            return all.stream().max(Comparator.comparing(EmailRiderVersion::getVersionNumber));
        }

        @Override
        public Optional<EmailRiderVersion> findActive(UUID eventId) {
            return all.stream().filter(EmailRiderVersion::isConfirmed).max(Comparator.comparing(EmailRiderVersion::getVersionNumber));
        }

        @Override
        public PageResult<EmailRiderVersion> findPage(UUID eventId, PageQuery page) {
            return page(all, page);
        }
    }
}
