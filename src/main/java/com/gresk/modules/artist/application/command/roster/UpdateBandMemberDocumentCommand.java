package com.gresk.modules.artist.application.command.roster;

import com.gresk.shared.domain.valueobject.IdentityDocumentType;

import java.time.LocalDate;
import java.util.UUID;

/** @param expiryDate {@code null} si el documento no caduca */
public record UpdateBandMemberDocumentCommand(UUID artistId, UUID bandMemberId, UUID promoterId, IdentityDocumentType documentType,
                                              String documentNumber, String issuingCountry, LocalDate expiryDate) {}
