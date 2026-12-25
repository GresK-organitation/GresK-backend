package com.gresk.modules.tastemaker.domain.model;

/** Un perfil nace verificado, porque lo da un administrador, y solo puede pasar a revocado. */
public enum TastemakerStatus {
    VERIFIED,
    REVOKED
}
