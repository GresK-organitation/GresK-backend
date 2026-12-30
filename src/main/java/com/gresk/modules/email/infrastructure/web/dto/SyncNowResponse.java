package com.gresk.modules.email.infrastructure.web.dto;

/** @param ingested mensajes leídos, estuvieran ya guardados o no */
public record SyncNowResponse(int ingested) {}
