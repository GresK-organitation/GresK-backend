package com.gresk.modules.overview.domain.service;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Propone a qué producción pertenece un email comparando su texto con el nombre del show, su
 * recinto y su cartel. Heurística transparente (cada punto se explica en {@code reasons}); solo
 * sugiere, nunca vincula por sí sola.
 */
public final class ShowSuggestionScorer {

    public record Candidate(UUID showId, String name, String venueName, List<String> artistNames) {}

    public record Suggestion(UUID showId, String name, int score, String confidence, List<String> reasons) {}

    private static final int MIN_TOKEN_LENGTH = 4;
    private static final int MIN_SCORE = 30;
    private static final int HIGH_SCORE = 70;
    private static final int MAX_RESULTS = 3;

    private ShowSuggestionScorer() {}

    public static List<Suggestion> suggest(String subject, String body, String fromName, List<Candidate> candidates) {
        String content = normalize(String.join(" ", nullToEmpty(subject), truncate(nullToEmpty(body), 3000)));
        // El remitente solo cuenta para reconocer a un artista ("Capital Boys Booking"); que se llame
        // como la sala o la promotora no debe vincular el correo a cualquier producción de ese nombre.
        String withSender = normalize(String.join(" ", nullToEmpty(subject), nullToEmpty(fromName),
                truncate(nullToEmpty(body), 3000)));
        if (withSender.isBlank()) return List.of();

        List<Suggestion> out = new ArrayList<>();
        for (Candidate c : candidates) {
            int score = 0;
            int signals = 0;
            List<String> reasons = new ArrayList<>();

            boolean nameIsVenue = !normalize(nullToEmpty(c.name())).isBlank()
                    && normalize(nullToEmpty(c.name())).equals(normalize(nullToEmpty(c.venueName())));
            if (mentions(content, c.name())) {
                // Un show que se llama igual que su sala es un nombre genérico: pesa poco y no basta solo.
                score += nameIsVenue ? 20 : 50;
                signals++;
                reasons.add("Menciona «" + c.name() + "»");
            }
            int artistPoints = 0;
            for (String artist : c.artistNames()) {
                if (artistPoints < 60 && mentions(withSender, artist)) {
                    artistPoints += 35;
                    reasons.add("Menciona al artista " + artist);
                }
            }
            if (artistPoints > 0) signals++;
            score += Math.min(artistPoints, 60);
            if (!nameIsVenue && mentions(content, c.venueName())) {
                score += 20;
                signals++;
                reasons.add("Menciona la sala " + c.venueName());
            }

            score = Math.min(score, 100);
            if (score >= MIN_SCORE) {
                // Confianza alta solo con dos señales independientes (nombre, artista, sala).
                String confidence = score >= HIGH_SCORE && signals >= 2 ? "ALTA" : "MEDIA";
                out.add(new Suggestion(c.showId(), c.name(), score, confidence, reasons));
            }
        }
        out.sort(Comparator.comparingInt(Suggestion::score).reversed());
        return out.size() > MAX_RESULTS ? out.subList(0, MAX_RESULTS) : out;
    }

    private static boolean mentions(String normalizedText, String phrase) {
        String p = normalize(nullToEmpty(phrase));
        if (p.length() < MIN_TOKEN_LENGTH) return false;
        return (" " + normalizedText + " ").contains(" " + p + " ");
    }

    static String normalize(String s) {
        String n = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        return n.toLowerCase().replaceAll("[^a-z0-9]+", " ").trim();
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    private static String truncate(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max);
    }
}
