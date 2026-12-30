package com.gresk.modules.account.application.port.in;



/** Si un email está libre para registrarse. */
public interface CheckEmailUseCase {

    boolean isAvailable(String email);
}
