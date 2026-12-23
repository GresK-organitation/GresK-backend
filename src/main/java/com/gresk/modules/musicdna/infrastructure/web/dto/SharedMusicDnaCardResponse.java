package com.gresk.modules.musicdna.infrastructure.web.dto;

/** Lo que ve cualquiera que abra el enlace. No dice de quién es. */
public record SharedMusicDnaCardResponse(String imageUrl, String summaryPhrase) {}
