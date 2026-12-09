package com.gresk.modules.musicdna.infrastructure.web;

/** Vista pública de una carta — nunca incluye el userId del dueño. */
public record PublicMusicDnaCardResponse(String imageUrl, String summaryPhrase) {}
