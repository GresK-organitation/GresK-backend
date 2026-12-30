package com.gresk.shared.domain.exception;

/**
 * Tipo de error de una {@link DomainException}. El dominio no conoce HTTP: la capa web decide el código de
 * estado de cada categoría.
 */
public enum ErrorCategory {
    /** Un dato recibido no es válido. */
    VALIDATION,
    /** No se sabe quién hace la petición, o sus credenciales no valen. */
    UNAUTHORIZED,
    /** El pago no se ha podido hacer. */
    PAYMENT_REQUIRED,
    /** Quien hace la petición no tiene permiso. */
    FORBIDDEN,
    /** El recurso no existe, o no es de quien lo pide. */
    NOT_FOUND,
    /** La operación choca con el estado actual del recurso. */
    CONFLICT,
    /** El recurso existió, pero ya no está disponible. */
    GONE,
    /** Los datos son correctos, pero una regla de negocio impide la operación. */
    BUSINESS_RULE,
    /** Se ha superado un límite de uso. */
    RATE_LIMITED,
    /** Un servicio externo ha fallado. */
    EXTERNAL_SERVICE,
    /** Un servicio necesario no está disponible ahora mismo. */
    SERVICE_UNAVAILABLE
}
