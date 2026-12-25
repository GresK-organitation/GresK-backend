package com.gresk.modules.email.application.port.in;

/** Termina la conexión cuando Google devuelve a la promotora. De quién es lo dice {@code state}, que solo vale una vez. */
public interface CompleteGmailConnectionUseCase {

    void execute(String code, String state);
}
