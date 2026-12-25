package com.gresk.modules.trends.application.command;

/** @param sourceUrl la portada del medio; {@code null} si no se indica */
public record RegisterFeedSourceCommand(String name, String feedUrl, String sourceUrl) {}
