package com.gresk.modules.passport.application.dto;

import com.gresk.modules.passport.domain.model.EarlyAccessConfig;

/**
 * El acceso anticipado de un evento, visto por alguien.
 *
 * @param remaining canjes que quedan
 * @param redeemed  si quien pregunta ya lo ha canjeado; {@code false} sin sesión
 */
public record EarlyAccessDetails(EarlyAccessConfig config, int remaining, boolean redeemed) {}
