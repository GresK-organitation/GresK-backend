package com.gresk.modules.artist.application.port.in.epk;

/** Cuenta una descarga y devuelve la dirección del fichero. No pide cuenta: tener el token es el permiso. */
public interface ResolvePublicEpkDownloadUseCase {

    String execute(String token);
}
