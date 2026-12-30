package com.gresk.modules.artist.application.dto.documents;

import com.gresk.modules.artist.domain.model.documents.DocumentExpiryAlert;

/** Un aviso con los nombres que hacen falta para mostrarlo. */
public record DocumentExpiryAlertDetails(DocumentExpiryAlert alert, String artistName, String bandMemberName) {}
