package com.gresk.modules.account.application.dto;

import com.gresk.modules.account.domain.model.AuthToken;

/** Lo que recibe quien inicia o renueva la sesión: el access token y el refresh token en claro. */
public record Session(AuthToken accessToken, String refreshToken) {

    @Override
    public String toString() {
        return "Session[***]";
    }
}
