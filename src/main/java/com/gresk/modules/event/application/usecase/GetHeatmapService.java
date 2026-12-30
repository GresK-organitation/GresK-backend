package com.gresk.modules.event.application.usecase;

import com.gresk.modules.event.application.port.in.GetHeatmapUseCase;
import com.gresk.modules.event.application.query.HeatmapQuery;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.model.HeatmapDay;
import com.gresk.modules.event.domain.port.out.EventRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetHeatmapService implements GetHeatmapUseCase {

    private final EventRepository events;

    @Override
    public List<HeatmapDay> execute(HeatmapQuery query) {
        YearMonth month = query.month();
        Map<LocalDate, List<Event>> byDay = events
                .findByPromoter(PromoterId.of(query.promoterId()), startOf(month), startOf(month.plusMonths(1))).stream()
                .collect(Collectors.groupingBy(event -> LocalDate.ofInstant(event.getEventDate(), ZoneOffset.UTC)));
        return month.atDay(1).datesUntil(month.plusMonths(1).atDay(1))
                .map(day -> toDay(day, byDay.getOrDefault(day, List.of())))
                .toList();
    }

    private static Instant startOf(YearMonth month) {
        return month.atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant();
    }

    private static HeatmapDay toDay(LocalDate day, List<Event> events) {
        double average = events.stream().map(Event::getCapacity)
                .mapToInt(capacity -> capacity != null ? capacity.soldPercentage() : 0)
                .average().orElse(0);
        return new HeatmapDay(day, events.size(), (int) Math.round(average));
    }
}
