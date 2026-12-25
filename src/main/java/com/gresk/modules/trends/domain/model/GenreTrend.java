package com.gresk.modules.trends.domain.model;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Cuántos conciertos hay de un género en un periodo y cuántos había en el anterior. */
public record GenreTrend(String genre, long currentCount, long previousCount) {

    private static final Comparator<GenreTrend> FASTEST_GROWTH_FIRST = Comparator.comparingDouble(GenreTrend::growthPercent).reversed()
            .thenComparing(Comparator.comparingLong(GenreTrend::currentCount).reversed())
            .thenComparing(GenreTrend::genre);

    /** Un género que antes no estaba crece un 100 %. */
    public double growthPercent() {
        if (previousCount == 0) return currentCount > 0 ? 100 : 0;
        return (currentCount - previousCount) * 100.0 / previousCount;
    }

    /** Los que más crecen primero. Entran también los que solo estaban en el periodo anterior, que han caído un 100 %. */
    public static List<GenreTrend> rank(List<GenreCount> current, List<GenreCount> previous, int limit) {
        Map<String, Long> now = byGenre(current);
        Map<String, Long> before = byGenre(previous);
        return Stream.concat(now.keySet().stream(), before.keySet().stream()).distinct()
                .map(genre -> new GenreTrend(genre, now.getOrDefault(genre, 0L), before.getOrDefault(genre, 0L)))
                .sorted(FASTEST_GROWTH_FIRST).limit(limit).toList();
    }

    private static Map<String, Long> byGenre(List<GenreCount> counts) {
        return counts.stream().collect(Collectors.toMap(GenreCount::genre, GenreCount::eventCount));
    }
}
