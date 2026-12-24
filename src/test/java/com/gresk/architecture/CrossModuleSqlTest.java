package com.gresk.architecture;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.BiConsumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * El SQL con el que un módulo lee tablas de otro, que ni ArchUnit ni Spring Modulith ven. Solo se admite el de esta lista: consultas
 * que cruzan muchas filas y no se pueden hacer llamando a las {@code api}. Escribir en la tabla de otro no se admite nunca. Está
 * explicado en {@code docs/modules/README.md}.
 */
class CrossModuleSqlTest {

    private static final Path MODULES = Path.of("src/main/java/com/gresk/modules");
    private static final Pattern OWN_TABLE = Pattern.compile("@(?:Table|JoinTable|CollectionTable)\\(\\s*name = \"(\\w+)\"");
    private static final Pattern READ = Pattern.compile("\\b(?:FROM|JOIN)\\s+([a-z_]+)\\b");
    private static final Pattern WRITE = Pattern.compile("\\b(?:INSERT INTO|UPDATE|DELETE FROM)\\s+([a-z_]+)\\b");

    /** Quién lee qué de quién. Antes de añadir algo, comprueba que no se puede pedir a la {@code api} de su dueño. */
    private static final Map<String, String> ALLOWED = Map.ofEntries(
            Map.entry("artist -> booking", "bookings"),
            Map.entry("artist -> contract", "contracts"),
            Map.entry("artist -> event", "event_artists, events"),
            Map.entry("discovery -> artist", "artist_explore_profile, artist_genres, artists"),
            Map.entry("discovery -> event", "event_artists, event_genres, events"),
            Map.entry("discovery -> journal", "journal_entries"),
            Map.entry("discovery -> passport", "passport_stamps"),
            Map.entry("discovery -> review", "reviews"),
            Map.entry("musicdna -> event", "event_genres, events"),
            Map.entry("musicdna -> journal", "journal_entries"),
            Map.entry("musicdna -> review", "reviews"),
            Map.entry("musicdna -> user", "users"),
            Map.entry("passport -> discovery", "user_artist_discovery"),
            Map.entry("passport -> event", "event_artists"),
            Map.entry("promoter -> artist", "artists"),
            Map.entry("promoter -> discovery", "artist_demand_signals"),
            Map.entry("promoter -> event", "event_artists, event_genres, events"),
            Map.entry("promoter -> review", "reviews"),
            Map.entry("promoter -> show", "shows"),
            Map.entry("promoter -> ticket", "tickets"),
            Map.entry("quotation -> event", "events"),
            Map.entry("review -> event", "event_artists"),
            Map.entry("trends -> artist", "artist_explore_profile, artists"),
            Map.entry("trends -> event", "event_artists, event_genres, events"),
            Map.entry("trends -> review", "reviews"),
            Map.entry("trends -> ticket", "tickets"));

    private final Map<Path, String> sources = sources();
    private final Map<String, String> owners = owners();

    @Test
    @DisplayName("Solo leen tablas de otros módulos las consultas de la lista")
    void lecturas() {
        Map<String, TreeSet<String>> found = new TreeMap<>();
        foreign(READ, (key, table) -> found.computeIfAbsent(key, k -> new TreeSet<>()).add(table));
        Map<String, String> actual = new TreeMap<>();
        found.forEach((key, tables) -> actual.put(key, String.join(", ", tables)));
        assertThat(actual).isEqualTo(new TreeMap<>(ALLOWED));
    }

    @Test
    @DisplayName("Nadie escribe en las tablas de otro módulo")
    void escrituras() {
        TreeSet<String> found = new TreeSet<>();
        foreign(WRITE, (key, table) -> found.add(key + ": " + table));
        assertThat(found).isEmpty();
    }

    private void foreign(Pattern pattern, BiConsumer<String, String> found) {
        sources.forEach((file, text) -> {
            Matcher matcher = pattern.matcher(text);
            while (matcher.find()) {
                String owner = owners.get(matcher.group(1));
                if (owner != null && !owner.equals(moduleOf(file))) found.accept(moduleOf(file) + " -> " + owner, matcher.group(1));
            }
        });
    }

    /** El dueño de una tabla es el módulo que tiene su entidad. */
    private Map<String, String> owners() {
        Map<String, String> owners = new HashMap<>();
        sources.forEach((file, text) -> OWN_TABLE.matcher(text).results().forEach(table -> owners.put(table.group(1), moduleOf(file))));
        assertThat(owners).containsEntry("events", "event").containsEntry("production_expenses", "expense");
        return owners;
    }

    private static String moduleOf(Path file) {
        return MODULES.relativize(file).getName(0).toString();
    }

    private static Map<Path, String> sources() {
        try (Stream<Path> files = Files.walk(MODULES)) {
            Map<Path, String> sources = new TreeMap<>();
            for (Path file : files.filter(path -> path.toString().endsWith(".java")).toList()) sources.put(file, Files.readString(file));
            return sources;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
