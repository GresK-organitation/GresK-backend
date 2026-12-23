package com.gresk.modules.artist.application.port.in.epk;

import com.gresk.modules.artist.application.dto.epk.ResolvedEpkDownload;

/** Endpoint público (sin autenticación de promotora): el token ES la autorización. */
public interface ResolvePublicEpkDownloadUseCase {
    ResolvedEpkDownload execute(String token);
}
