package com.gresk.modules.journal.application.usecase;

import com.gresk.modules.journal.domain.model.JournalEntry;
import com.gresk.modules.journal.domain.model.JournalEntrySource;
import com.gresk.modules.journal.domain.model.JournalReportStatus;
import com.gresk.modules.journal.domain.model.PendingJournalReport;
import com.gresk.modules.journal.domain.port.out.JournalEntryFilter;
import com.gresk.modules.journal.domain.port.out.JournalEntryRepository;
import com.gresk.modules.journal.domain.port.out.JournalReportRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.JournalEntryId;
import com.gresk.shared.domain.id.UserId;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

/** El diario y sus reportes, en memoria. */
class InMemoryJournal implements JournalEntryRepository, JournalReportRepository {

    private static final class Report {
        private final JournalEntryId entry;
        private final UserId reporter;
        private JournalReportStatus status = JournalReportStatus.PENDING;

        private Report(JournalEntryId entry, UserId reporter) {
            this.entry = entry;
            this.reporter = reporter;
        }
    }

    private final Map<JournalEntryId, JournalEntry> entries = new LinkedHashMap<>();
    private final List<Report> reports = new ArrayList<>();

    @Override
    public JournalEntry save(JournalEntry entry) {
        entries.put(entry.getId(), entry);
        return entry;
    }

    @Override
    public Optional<JournalEntry> findById(JournalEntryId id) {
        return Optional.ofNullable(entries.get(id));
    }

    @Override
    public List<JournalEntry> findAllById(Collection<JournalEntryId> ids) {
        return entries.values().stream().filter(entry -> ids.contains(entry.getId())).toList();
    }

    @Override
    public PageResult<JournalEntry> find(JournalEntryFilter filter, PageQuery page) {
        return page(entries.values().stream().filter(entry -> entry.belongsTo(filter.userId()))
                .filter(entry -> filter.artistId() == null || filter.artistId().equals(entry.getContent().artistId()))
                .filter(entry -> filter.genre() == null || filter.genre() == entry.getContent().genre()).toList(), page);
    }

    @Override
    public List<JournalEntry> findRecentPublicWithMedia(Collection<UserId> authors, Instant since, UserId viewer, int limit) {
        return shown(viewer).filter(entry -> isShared(entry, authors)).filter(entry -> entry.getCreatedAt().isAfter(since)).limit(limit).toList();
    }

    @Override
    public List<JournalEntry> findEventMedia(EventId eventId, Collection<UserId> authors, UserId viewer, int limit) {
        return shown(viewer).filter(entry -> eventId.equals(entry.getContent().eventId()))
                .filter(entry -> entry.belongsTo(viewer) || isShared(entry, authors)).limit(limit).toList();
    }

    @Override
    public void delete(JournalEntryId id) {
        entries.remove(id);
    }

    @Override
    public void report(JournalEntryId entryId, UserId reporterId) {
        if (!hasReported(reporterId, entryId)) reports.add(new Report(entryId, reporterId));
    }

    @Override
    public boolean isRemoved(JournalEntryId entryId) {
        return with(entryId, JournalReportStatus.REMOVED).findAny().isPresent();
    }

    @Override
    public PageResult<PendingJournalReport> findPending(PageQuery page) {
        return page(reports.stream().filter(report -> report.status == JournalReportStatus.PENDING).map(report -> report.entry).distinct()
                .map(entry -> new PendingJournalReport(entry, with(entry, JournalReportStatus.PENDING).count(), Instant.EPOCH)).toList(), page);
    }

    @Override
    public int resolvePending(JournalEntryId entryId, JournalReportStatus status, UserId adminId) {
        List<Report> pending = with(entryId, JournalReportStatus.PENDING).toList();
        pending.forEach(report -> report.status = status);
        return pending.size();
    }

    private Stream<JournalEntry> shown(UserId viewer) {
        return entries.values().stream().filter(entry -> !entry.getMedia().isEmpty())
                .filter(entry -> !isRemoved(entry.getId()) && !hasReported(viewer, entry.getId()));
    }

    private static boolean isShared(JournalEntry entry, Collection<UserId> authors) {
        return entry.isPublic() && entry.getSource() == JournalEntrySource.MANUAL && authors.contains(entry.getUserId());
    }

    private boolean hasReported(UserId reporter, JournalEntryId entryId) {
        return reports.stream().anyMatch(report -> report.entry.equals(entryId) && report.reporter.equals(reporter));
    }

    private Stream<Report> with(JournalEntryId entryId, JournalReportStatus status) {
        return reports.stream().filter(report -> report.entry.equals(entryId) && report.status == status);
    }

    private static <T> PageResult<T> page(List<T> all, PageQuery page) {
        return new PageResult<>(all.stream().skip(page.offset()).limit(page.size()).toList(), page, all.size());
    }
}
