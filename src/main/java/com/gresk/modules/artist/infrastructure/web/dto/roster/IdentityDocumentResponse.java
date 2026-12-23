package com.gresk.modules.artist.infrastructure.web.dto.roster;

import com.gresk.shared.domain.valueobject.IdentityDocumentType;

import java.time.LocalDate;

/** @param expiryDate {@code null} si no caduca */
public record IdentityDocumentResponse(IdentityDocumentType documentType, String documentNumber, String issuingCountry,
                                       LocalDate expiryDate) {}
