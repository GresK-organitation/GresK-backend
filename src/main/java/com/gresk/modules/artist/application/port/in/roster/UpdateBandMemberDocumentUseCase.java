package com.gresk.modules.artist.application.port.in.roster;

import com.gresk.modules.artist.application.command.roster.UpdateBandMemberDocumentCommand;
import com.gresk.modules.artist.domain.model.roster.BandMember;

/** Añade un documento a un músico o renueva el que ya tenía de ese tipo. */
public interface UpdateBandMemberDocumentUseCase {

    BandMember execute(UpdateBandMemberDocumentCommand command);
}
