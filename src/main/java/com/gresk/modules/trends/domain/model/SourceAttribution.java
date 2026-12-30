package com.gresk.modules.trends.domain.model;

/** El medio al que se atribuye una crónica, tal como se llamaba al publicarla. {@code sourceUrl} puede faltar. */
public record SourceAttribution(String sourceName, String sourceUrl) {}
