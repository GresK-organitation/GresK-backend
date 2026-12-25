package com.gresk.modules.email.infrastructure.web.dto;

import java.time.Instant;

/**
 * @param connected    si se puede leer y enviar ahora mismo
 * @param gmailAddress null si nunca se ha conectado
 * @param status       CONNECTED, ERROR (la última lectura falló y se reintenta) o EXPIRED (hay que volver a conectar); null si no hay cuenta
 * @param lastError    por qué falló la última lectura; null si fue bien
 */
public record GmailStatusResponse(boolean connected, String gmailAddress, String status, String lastError, Instant lastSyncedAt) {}
